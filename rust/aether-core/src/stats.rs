//! Allocation-light runtime statistics.
//!
//! Both structures are fixed-capacity ring buffers: once warm they never
//! allocate again, which keeps the overlay and dashboard free of GC pressure.

use std::collections::VecDeque;

/// Rolling frame-time window measured from the app's own `Choreographer`
/// callbacks. It describes *Aether's* frame pacing, never Minecraft's.
#[derive(Debug, Clone)]
pub struct FrameStats {
    capacity: usize,
    times: VecDeque<f32>,
    total_frames: u64,
    dropped_samples: u64,
}

impl FrameStats {
    pub fn new(capacity: usize) -> Self {
        Self {
            capacity: capacity.clamp(8, 600),
            times: VecDeque::with_capacity(capacity.clamp(8, 600)),
            total_frames: 0,
            dropped_samples: 0,
        }
    }

    /// Record one frame interval in milliseconds. Non-finite or absurd values
    /// are discarded so a paused/backgrounded app cannot poison the average.
    pub fn record(&mut self, frame_ms: f32) {
        if !frame_ms.is_finite() || frame_ms <= 0.0 || frame_ms > 5_000.0 {
            self.dropped_samples += 1;
            return;
        }
        if self.times.len() == self.capacity {
            self.times.pop_front();
        }
        self.times.push_back(frame_ms);
        self.total_frames += 1;
    }

    pub fn len(&self) -> usize {
        self.times.len()
    }

    pub fn is_empty(&self) -> bool {
        self.times.is_empty()
    }

    pub fn total_frames(&self) -> u64 {
        self.total_frames
    }

    pub fn instant_fps(&self) -> f32 {
        match self.times.back() {
            Some(&ms) if ms > 0.0 => 1000.0 / ms,
            _ => 0.0,
        }
    }

    pub fn average_frame_ms(&self) -> f32 {
        if self.times.is_empty() {
            return 0.0;
        }
        self.times.iter().sum::<f32>() / self.times.len() as f32
    }

    pub fn average_fps(&self) -> f32 {
        let avg = self.average_frame_ms();
        if avg > 0.0 {
            1000.0 / avg
        } else {
            0.0
        }
    }

    pub fn min_fps(&self) -> f32 {
        if self.times.is_empty() {
            return 0.0;
        }
        self.times.iter().fold(f32::INFINITY, |acc, ms| {
            if *ms > 0.0 {
                acc.min(1000.0 / ms)
            } else {
                acc
            }
        })
    }

    /// Frame time at the given percentile (1.0 = worst frame).
    pub fn percentile_frame_ms(&self, p: f32) -> f32 {
        if self.times.is_empty() {
            return 0.0;
        }
        let mut sorted: Vec<f32> = self.times.iter().copied().collect();
        sorted.sort_by(|a, b| a.partial_cmp(b).unwrap_or(std::cmp::Ordering::Equal));
        let idx = ((sorted.len() - 1) as f32 * p.clamp(0.0, 1.0)).round() as usize;
        sorted[idx]
    }

    pub fn jank_ratio(&self) -> f32 {
        if self.times.is_empty() {
            return 0.0;
        }
        let janky = self.times.iter().filter(|&&ms| ms > 32.0).count();
        janky as f32 / self.times.len() as f32
    }

    /// Down-sampled FPS history suitable for a sparkline (max `points` values).
    pub fn history(&self, points: usize) -> Vec<f32> {
        let n = self.times.len();
        if n == 0 || points == 0 {
            return Vec::new();
        }
        if n <= points {
            return self.times.iter().map(|&ms| 1000.0 / ms).collect();
        }
        let step = n as f32 / points as f32;
        (0..points)
            .map(|i| {
                let idx = ((i as f32 * step) as usize).min(n - 1);
                1000.0 / self.times[idx]
            })
            .collect()
    }

    pub fn reset(&mut self) {
        self.times.clear();
        self.total_frames = 0;
        self.dropped_samples = 0;
    }
}

/// Click-per-second counter over a sliding window.
#[derive(Debug, Clone)]
pub struct CpsCounter {
    window_ms: u64,
    events: VecDeque<u64>,
    peak: u32,
    total: u64,
}

impl CpsCounter {
    pub fn new(window_ms: u64) -> Self {
        Self {
            window_ms: window_ms.clamp(200, 5_000),
            events: VecDeque::with_capacity(64),
            peak: 0,
            total: 0,
        }
    }

    pub fn window_ms(&self) -> u64 {
        self.window_ms
    }

    pub fn set_window(&mut self, window_ms: u64) {
        self.window_ms = window_ms.clamp(200, 5_000);
    }

    /// Register a click at `now_ms` (monotonic clock).
    pub fn record(&mut self, now_ms: u64) -> u32 {
        self.events.push_back(now_ms);
        self.total += 1;
        self.prune(now_ms);
        let cps = self.cps(now_ms);
        self.peak = self.peak.max(cps);
        cps
    }

    /// Clicks inside the window, extrapolated to a per-second rate.
    pub fn cps(&self, now_ms: u64) -> u32 {
        // Signed arithmetic: an event that happens exactly `window_ms` ago is
        // still inside the window, and early timestamps (now < window) must not
        // collapse the cutoff to zero.
        let cutoff = now_ms as i64 - self.window_ms as i64;
        let count = self.events.iter().filter(|&&t| t as i64 >= cutoff).count();
        if self.window_ms == 1_000 {
            count as u32
        } else {
            ((count as f64 * 1_000.0) / self.window_ms as f64).round() as u32
        }
    }

    pub fn peak(&self) -> u32 {
        self.peak
    }

    pub fn total(&self) -> u64 {
        self.total
    }

    /// Drop timestamps that can no longer influence the window. Called on every
    /// record, so memory is bounded by the click rate times the window length.
    pub fn prune(&mut self, now_ms: u64) {
        let cutoff = now_ms as i64 - self.window_ms as i64;
        while let Some(&front) = self.events.front() {
            if (front as i64) < cutoff {
                self.events.pop_front();
            } else {
                break;
            }
        }
    }

    pub fn reset(&mut self) {
        self.events.clear();
        self.peak = 0;
        self.total = 0;
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn frame_stats_average_and_instant() {
        let mut s = FrameStats::new(60);
        for _ in 0..10 {
            s.record(10.0);
        }
        assert!((s.average_fps() - 100.0).abs() < 0.01);
        assert!((s.instant_fps() - 100.0).abs() < 0.01);
        assert_eq!(s.total_frames(), 10);
    }

    #[test]
    fn frame_stats_ring_is_bounded() {
        let mut s = FrameStats::new(16);
        for i in 0..100 {
            s.record(8.0 + (i % 5) as f32);
        }
        assert_eq!(s.len(), 16);
        assert_eq!(s.total_frames(), 100);
    }

    #[test]
    fn frame_stats_rejects_garbage() {
        let mut s = FrameStats::new(30);
        s.record(f32::NAN);
        s.record(-1.0);
        s.record(99_999.0);
        assert!(s.is_empty());
        assert_eq!(s.average_fps(), 0.0);
    }

    #[test]
    fn percentiles_are_sorted() {
        let mut s = FrameStats::new(100);
        for ms in [8.0, 16.0, 33.0, 66.0] {
            s.record(ms);
        }
        assert!((s.percentile_frame_ms(0.0) - 8.0).abs() < 0.01);
        assert!((s.percentile_frame_ms(1.0) - 66.0).abs() < 0.01);
        assert!(s.jank_ratio() > 0.0);
    }

    #[test]
    fn history_is_downsampled() {
        let mut s = FrameStats::new(200);
        for _ in 0..200 {
            s.record(16.0);
        }
        assert_eq!(s.history(40).len(), 40);
    }

    #[test]
    fn cps_counts_inside_window_only() {
        let mut c = CpsCounter::new(1_000);
        for t in 0..5 {
            c.record(1_000 + t * 100);
        }
        assert_eq!(c.cps(1_400), 5);
        assert_eq!(c.cps(3_000), 0);
    }

    #[test]
    fn cps_peak_and_total_tracked() {
        let mut c = CpsCounter::new(1_000);
        for t in 0..12 {
            c.record(t * 50);
        }
        assert_eq!(c.total(), 12);
        assert!(c.peak() >= 8);
    }

    #[test]
    fn cps_prunes_old_events() {
        let mut c = CpsCounter::new(500);
        for t in 0..500 {
            c.record(t * 10);
        }
        assert!(c.events.len() <= 52, "events: {}", c.events.len());
    }

    #[test]
    fn cps_scales_short_windows() {
        let mut c = CpsCounter::new(500);
        c.record(100);
        c.record(200);
        c.record(300);
        assert_eq!(c.cps(300), 6);
    }

    #[test]
    fn cps_counts_events_at_window_boundary() {
        let mut c = CpsCounter::new(1_000);
        assert_eq!(c.record(0), 1);
        for t in 1..5 {
            c.record(t * 100);
        }
        assert_eq!(c.cps(400), 5);
        assert_eq!(c.cps(1_000), 5);
        assert_eq!(c.cps(1_001), 4);
    }

    #[test]
    fn min_fps_is_the_slowest_instantaneous_rate() {
        let mut s = FrameStats::new(16);
        s.record(10.0); // 100 fps
        s.record(50.0); // 20 fps
        assert_eq!(s.min_fps(), 20.0);
        assert!(s.average_fps() > s.min_fps());
    }
}
