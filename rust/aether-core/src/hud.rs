//! HUD layout model and editor math.
//!
//! Coordinates live in a resolution-independent *reference canvas* of
//! [`CANVAS_W`] x [`CANVAS_H`] dp. The Compose editor scales that canvas to the
//! real device, so a saved layout looks the same on a 6.1" phone and a tablet.
//! All editor operations (drag, resize, snap, align, reorder) are pure functions
//! so they can be unit tested without a device.

use serde::{Deserialize, Serialize};

pub const CANVAS_W: f32 = 360.0;
pub const CANVAS_H: f32 = 780.0;

pub const MIN_ELEMENT_W: f32 = 36.0;
pub const MIN_ELEMENT_H: f32 = 16.0;

/// Supported HUD element kinds. Unknown kinds are preserved but rendered as
/// "unsupported" placeholders so that forward-compatible configs never crash.
pub const KNOWN_KINDS: &[&str] = &[
    "fps",
    "cps",
    "ping",
    "coords",
    "direction",
    "keystrokes",
    "armor",
    "health",
    "compass",
    "stopwatch",
    "session",
    "crosshair",
    "text",
];

#[derive(Serialize, Deserialize, Clone, Debug, PartialEq)]
#[serde(default)]
pub struct HudElement {
    pub id: String,
    pub kind: String,
    pub label: String,
    pub x: f32,
    pub y: f32,
    pub w: f32,
    pub h: f32,
    pub scale: f32,
    pub opacity: f32,
    pub text_size: f32,
    pub visible: bool,
    pub locked: bool,
    pub layer: u32,
    pub color: String,
}

impl Default for HudElement {
    fn default() -> Self {
        Self {
            id: String::new(),
            kind: "text".into(),
            label: String::new(),
            x: 8.0,
            y: 8.0,
            w: 96.0,
            h: 22.0,
            scale: 1.0,
            opacity: 1.0,
            text_size: 13.0,
            visible: true,
            locked: false,
            layer: 0,
            color: "#FFFFFF".into(),
        }
    }
}

#[derive(Serialize, Deserialize, Clone, Debug, PartialEq)]
#[serde(default)]
pub struct HudLayout {
    pub grid: f32,
    pub snap: bool,
    pub guides: bool,
    pub master_scale: f32,
    pub master_opacity: f32,
    pub elements: Vec<HudElement>,
}

impl Default for HudLayout {
    fn default() -> Self {
        Self {
            grid: 8.0,
            snap: true,
            guides: true,
            master_scale: 1.0,
            master_opacity: 1.0,
            elements: default_elements(),
        }
    }
}

#[allow(clippy::too_many_arguments)]
fn element(
    id: &str,
    kind: &str,
    label: &str,
    x: f32,
    y: f32,
    w: f32,
    h: f32,
    layer: u32,
) -> HudElement {
    HudElement {
        id: id.into(),
        kind: kind.into(),
        label: label.into(),
        x,
        y,
        w,
        h,
        layer,
        ..HudElement::default()
    }
}

pub fn default_elements() -> Vec<HudElement> {
    vec![
        element("fps", "fps", "", 8.0, 8.0, 92.0, 22.0, 1),
        element("cps", "cps", "", 260.0, 8.0, 92.0, 22.0, 1),
        element("coords", "coords", "", 8.0, 740.0, 150.0, 22.0, 1),
        element("keystrokes", "keystrokes", "", 268.0, 690.0, 84.0, 72.0, 1),
        element("crosshair", "crosshair", "", 168.0, 378.0, 24.0, 24.0, 2),
        element("health", "health", "", 8.0, 40.0, 120.0, 12.0, 1),
    ]
}

impl HudLayout {
    pub fn validate(&mut self) -> Vec<String> {
        let mut warnings = Vec::new();
        if self.grid.is_nan() || !(2.0..=32.0).contains(&self.grid) {
            self.grid = 8.0;
        }
        self.master_scale = sanitize(self.master_scale, 0.5, 1.8);
        self.master_opacity = sanitize(self.master_opacity, 0.2, 1.0);
        if self.elements.len() > 64 {
            self.elements.truncate(64);
            warnings.push("HUD element limit reached".into());
        }
        let mut any_unsupported = false;
        for e in self.elements.iter_mut() {
            e.scale = sanitize(e.scale, 0.5, 2.0);
            e.opacity = sanitize(e.opacity, 0.1, 1.0);
            e.text_size = sanitize(e.text_size, 8.0, 32.0);
            e.w = sanitize(e.w, MIN_ELEMENT_W, CANVAS_W);
            e.h = sanitize(e.h, MIN_ELEMENT_H, CANVAS_H);
            let rect = clamp_rect(e.x, e.y, e.w, e.h);
            e.x = rect.0;
            e.y = rect.1;
            e.w = rect.2;
            e.h = rect.3;
            if !KNOWN_KINDS.contains(&e.kind.as_str()) {
                any_unsupported = true;
            }
        }
        if any_unsupported {
            warnings.push("some HUD elements use an unknown kind".into());
        }
        warnings
    }

    pub fn get(&self, id: &str) -> Option<&HudElement> {
        self.elements.iter().find(|e| e.id == id)
    }

    pub fn get_mut(&mut self, id: &str) -> Option<&mut HudElement> {
        self.elements.iter_mut().find(|e| e.id == id)
    }

    pub fn bring_to_front(&mut self, id: &str) {
        let next = self.max_layer() + 1;
        if let Some(e) = self.get_mut(id) {
            e.layer = next;
        }
    }

    pub fn send_to_back(&mut self, id: &str) {
        let min = self.min_layer().saturating_sub(1);
        if let Some(e) = self.get_mut(id) {
            e.layer = min;
        }
    }

    pub fn max_layer(&self) -> u32 {
        self.elements.iter().map(|e| e.layer).max().unwrap_or(0)
    }

    pub fn min_layer(&self) -> u32 {
        self.elements.iter().map(|e| e.layer).min().unwrap_or(0)
    }

    /// Elements ordered back-to-front, as the renderer needs them.
    pub fn render_order(&self) -> Vec<&HudElement> {
        let mut items: Vec<&HudElement> = self.elements.iter().filter(|e| e.visible).collect();
        items.sort_by_key(|e| e.layer);
        items
    }

    pub fn set_rect(
        &mut self,
        id: &str,
        x: f32,
        y: f32,
        w: f32,
        h: f32,
    ) -> Option<(f32, f32, f32, f32)> {
        let (cx, cy, cw, ch) = clamp_rect(x, y, w, h);
        let e = self.get_mut(id)?;
        if e.locked {
            return Some((e.x, e.y, e.w, e.h));
        }
        e.x = cx;
        e.y = cy;
        e.w = cw;
        e.h = ch;
        Some((cx, cy, cw, ch))
    }

    pub fn toggle_visibility(&mut self, id: &str) -> Option<bool> {
        let e = self.get_mut(id)?;
        e.visible = !e.visible;
        Some(e.visible)
    }

    /// Compute a snapped position for a dragged rect plus alignment guides.
    pub fn snap_rect(
        &self,
        id: &str,
        x: f32,
        y: f32,
        w: f32,
        h: f32,
        threshold: f32,
    ) -> SnapResult {
        let mut out_x = x;
        let mut out_y = y;
        let mut guides: Vec<Guide> = Vec::new();

        // 1. Alignment with other elements takes precedence over the grid.
        let mut best_dx = threshold;
        let mut best_dy = threshold;

        for other in self.elements.iter().filter(|e| e.id != id && e.visible) {
            let v_candidates = [
                (other.x, out_x),                           // left / left
                (other.x + other.w, out_x + w),             // right / right
                (other.x + other.w * 0.5, out_x + w * 0.5), // centres
                (other.x, out_x + w),                       // snap my right to their left
                (other.x + other.w, out_x),                 // snap my left to their right
            ];
            for (target, mine) in v_candidates {
                let delta = target - mine;
                if delta.abs() < best_dx {
                    best_dx = delta.abs();
                    out_x = x + delta;
                    guides.retain(|g| g.axis != "vertical");
                    guides.push(Guide {
                        axis: "vertical".into(),
                        position: target,
                    });
                }
            }

            let h_candidates = [
                (other.y, out_y),
                (other.y + other.h, out_y + h),
                (other.y + other.h * 0.5, out_y + h * 0.5),
            ];
            for (target, mine) in h_candidates {
                let delta = target - mine;
                if delta.abs() < best_dy {
                    best_dy = delta.abs();
                    out_y = y + delta;
                    guides.retain(|g| g.axis != "horizontal");
                    guides.push(Guide {
                        axis: "horizontal".into(),
                        position: target,
                    });
                }
            }
        }

        // 2. Canvas centre lines.
        for (target, mine, axis) in [
            (CANVAS_W * 0.5, out_x + w * 0.5, "vertical"),
            (CANVAS_H * 0.5, out_y + h * 0.5, "horizontal"),
        ] {
            let delta = target - mine;
            if delta.abs() < threshold * 1.5 {
                if axis == "vertical" {
                    out_x += delta;
                } else {
                    out_y += delta;
                }
                guides.push(Guide {
                    axis: axis.into(),
                    position: target,
                });
            }
        }

        // 3. Grid fallback when no alignment was found.
        if self.snap && self.grid > 0.0 {
            if best_dx >= threshold {
                out_x = (x / self.grid).round() * self.grid;
            }
            if best_dy >= threshold {
                out_y = (y / self.grid).round() * self.grid;
            }
        }

        let (cx, cy, _, _) = clamp_rect(out_x, out_y, w, h);
        SnapResult {
            x: cx,
            y: cy,
            guides,
        }
    }

    pub fn reset(&mut self) {
        *self = HudLayout::default();
    }

    pub fn duplicate(&mut self, id: &str) -> Option<String> {
        let mut copy = self.get(id)?.clone();
        let new_id = format!("{id}-{}", self.elements.len());
        copy.id = new_id.clone();
        copy.x = (copy.x + 12.0).min(CANVAS_W - copy.w);
        copy.y = (copy.y + 12.0).min(CANVAS_H - copy.h);
        copy.layer = self.max_layer() + 1;
        self.elements.push(copy);
        Some(new_id)
    }
}

#[derive(Serialize, Deserialize, Clone, Debug, PartialEq)]
pub struct Guide {
    pub axis: String,
    pub position: f32,
}

#[derive(Serialize, Deserialize, Clone, Debug, PartialEq)]
pub struct SnapResult {
    pub x: f32,
    pub y: f32,
    pub guides: Vec<Guide>,
}

fn sanitize(v: f32, min: f32, max: f32) -> f32 {
    if v.is_nan() {
        min
    } else {
        v.clamp(min, max)
    }
}

/// Keep a rect fully inside the reference canvas, preserving size where possible.
pub fn clamp_rect(x: f32, y: f32, w: f32, h: f32) -> (f32, f32, f32, f32) {
    let w = sanitize(w, MIN_ELEMENT_W, CANVAS_W);
    let h = sanitize(h, MIN_ELEMENT_H, CANVAS_H);
    let x = if x.is_nan() { 0.0 } else { x };
    let y = if y.is_nan() { 0.0 } else { y };
    (x.clamp(0.0, CANVAS_W - w), y.clamp(0.0, CANVAS_H - h), w, h)
}

/// Map a rect from the reference canvas into real pixels.
pub fn to_screen(rect: (f32, f32, f32, f32), scale_x: f32, scale_y: f32) -> (f32, f32, f32, f32) {
    (
        rect.0 * scale_x,
        rect.1 * scale_y,
        rect.2 * scale_x,
        rect.3 * scale_y,
    )
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn default_layout_is_valid() {
        let mut layout = HudLayout::default();
        assert!(layout.validate().is_empty());
        assert_eq!(layout.elements.len(), 6);
        for e in &layout.elements {
            assert!(KNOWN_KINDS.contains(&e.kind.as_str()));
            assert!(e.x + e.w <= CANVAS_W + 0.01);
            assert!(e.y + e.h <= CANVAS_H + 0.01);
        }
    }

    #[test]
    fn clamp_keeps_element_on_canvas() {
        let mut layout = HudLayout::default();
        layout.set_rect("fps", 1000.0, -50.0, 92.0, 22.0).unwrap();
        let e = layout.get("fps").unwrap();
        assert_eq!(e.x, CANVAS_W - 92.0);
        assert_eq!(e.y, 0.0);
    }

    #[test]
    fn resize_respects_minimums() {
        let mut layout = HudLayout::default();
        layout.set_rect("fps", 0.0, 0.0, 1.0, 1.0).unwrap();
        let e = layout.get("fps").unwrap();
        assert_eq!(e.w, MIN_ELEMENT_W);
        assert_eq!(e.h, MIN_ELEMENT_H);
    }

    #[test]
    fn locked_elements_do_not_move() {
        let mut layout = HudLayout::default();
        layout.get_mut("fps").unwrap().locked = true;
        layout.set_rect("fps", 200.0, 200.0, 92.0, 22.0);
        let e = layout.get("fps").unwrap();
        assert_eq!(e.x, 8.0);
    }

    #[test]
    fn grid_snapping_rounds_to_nearest_cell() {
        let layout = HudLayout::default();
        let res = layout.snap_rect("fps", 101.0, 101.0, 40.0, 20.0, 3.0);
        assert_eq!(res.x % 8.0, 0.0);
        assert_eq!(res.y % 8.0, 0.0);
    }

    #[test]
    fn alignment_produces_guides() {
        let layout = HudLayout::default();
        // cps sits at x=260; dragging another element near that column aligns it.
        let res = layout.snap_rect("coords", 258.0, 300.0, 40.0, 20.0, 6.0);
        assert_eq!(res.x, 260.0);
        assert!(res.guides.iter().any(|g| g.axis == "vertical"));
    }

    #[test]
    fn canvas_centre_guide() {
        let layout = HudLayout::default();
        let res = layout.snap_rect("health", 160.0, 200.0, 40.0, 20.0, 6.0);
        assert_eq!(res.x + 20.0, CANVAS_W / 2.0);
    }

    #[test]
    fn layers_reorder() {
        let mut layout = HudLayout::default();
        layout.bring_to_front("fps");
        assert_eq!(layout.max_layer(), layout.get("fps").unwrap().layer);
        layout.send_to_back("fps");
        assert_eq!(layout.min_layer(), layout.get("fps").unwrap().layer);
        let order = layout.render_order();
        assert_eq!(order.last().unwrap().id, "crosshair");
    }

    #[test]
    fn hidden_elements_are_not_rendered() {
        let mut layout = HudLayout::default();
        layout.toggle_visibility("cps");
        assert!(!layout.render_order().iter().any(|e| e.id == "cps"));
    }

    #[test]
    fn duplicate_offsets_the_copy() {
        let mut layout = HudLayout::default();
        let id = layout.duplicate("fps").unwrap();
        let copy = layout.get(&id).unwrap();
        assert_eq!(copy.x, 20.0);
        assert!(copy.layer > 1);
    }

    #[test]
    fn screen_projection_scales() {
        let (x, y, w, h) = to_screen((10.0, 20.0, 30.0, 40.0), 2.0, 3.0);
        assert_eq!((x, y, w, h), (20.0, 60.0, 60.0, 120.0));
    }
}
