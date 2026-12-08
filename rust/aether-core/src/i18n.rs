//! Localization: locale resolution plus JSON string catalogs.
//!
//! Exactly two catalogs ship: Turkish and English. Azerbaijani falls back to
//! Turkish; every other device locale falls back to English. A manual selection
//! always wins over the device locale.

use std::collections::BTreeMap;
use std::fmt;

use serde::{Deserialize, Serialize};

#[derive(Serialize, Deserialize, Clone, Copy, Debug, PartialEq, Eq)]
#[serde(rename_all = "snake_case")]
pub enum Language {
    Turkish,
    English,
}

impl Language {
    pub fn code(self) -> &'static str {
        match self {
            Language::Turkish => "tr",
            Language::English => "en",
        }
    }

    pub fn from_code(code: &str) -> Option<Self> {
        match code.trim().to_ascii_lowercase().as_str() {
            "tr" | "turkish" | "türkçe" => Some(Language::Turkish),
            "en" | "english" => Some(Language::English),
            _ => None,
        }
    }
}

impl fmt::Display for Language {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(self.code())
    }
}

/// Resolve a BCP-47 tag (`tr-TR`, `az-Latn-AZ`, `en-GB`, ...) to a catalog.
/// Turkish and Azerbaijani map to Turkish; everything else to English.
pub fn resolve(locale: &str) -> Language {
    let primary = locale
        .split(['-', '_'])
        .next()
        .unwrap_or("")
        .trim()
        .to_ascii_lowercase();
    match primary.as_str() {
        "tr" | "az" => Language::Turkish,
        _ => Language::English,
    }
}

#[derive(Debug)]
pub struct StringError(pub String);

impl fmt::Display for StringError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(&self.0)
    }
}

impl std::error::Error for StringError {}

/// An immutable string catalog loaded from `strings-<lang>.json`.
#[derive(Clone, Debug)]
pub struct Strings {
    language: Language,
    map: BTreeMap<String, String>,
}

impl Strings {
    pub fn from_json(language: Language, raw: &str) -> Result<Self, StringError> {
        let map: BTreeMap<String, String> = serde_json::from_str(raw)
            .map_err(|e| StringError(format!("{} catalog: {e}", language.code())))?;
        Ok(Self { language, map })
    }

    pub fn language(&self) -> Language {
        self.language
    }

    pub fn len(&self) -> usize {
        self.map.len()
    }

    pub fn is_empty(&self) -> bool {
        self.map.is_empty()
    }

    /// Look up a key; unknown keys return the key itself so the UI stays
    /// readable instead of showing a blank label.
    /// Merge two catalogs: every key in `fallback` is available, and keys present
    /// in `self` win. This keeps a partially translated catalog usable.
    pub fn merged_with(&self, fallback: &Strings) -> Strings {
        let mut map = fallback.map.clone();
        map.extend(self.map.clone());
        Strings {
            language: self.language,
            map,
        }
    }

    pub fn get<'a>(&'a self, key: &'a str) -> &'a str {
        self.map.get(key).map(String::as_str).unwrap_or(key)
    }

    /// Look up and substitute `{0}`, `{1}`, ... positional arguments.
    pub fn format(&self, key: &str, args: &[&str]) -> String {
        let mut out = self.get(key).to_string();
        for (i, arg) in args.iter().enumerate() {
            out = out.replace(&format!("{{{i}}}"), arg);
        }
        out
    }

    pub fn keys(&self) -> impl Iterator<Item = &String> {
        self.map.keys()
    }

    pub fn to_json(&self) -> String {
        serde_json::to_string(&self.map).unwrap_or_else(|_| "{}".to_string())
    }
}

/// Keys present in `reference` but missing from `other` (used by tests and by
/// the `i18n-audit` CI job to keep the two catalogs in sync).
pub fn missing_keys(reference: &Strings, other: &Strings) -> Vec<String> {
    reference
        .keys()
        .filter(|k| !other.map.contains_key(*k))
        .cloned()
        .collect()
}

#[cfg(test)]
mod tests {
    use super::*;

    const SAMPLE_TR: &str = r#"{"app.name":"Aether","greet":"Merhaba {0}"}"#;
    const SAMPLE_EN: &str = r#"{"app.name":"Aether","greet":"Hello {0}"}"#;

    #[test]
    fn locale_resolution_matrix() {
        for tag in ["tr-TR", "tr", "az-AZ", "az-Latn-AZ", "TR_tr", "tr-TR-x"] {
            assert_eq!(resolve(tag), Language::Turkish, "{tag}");
        }
        for tag in [
            "en-US", "en-GB", "en", "ru-RU", "de-DE", "ar-SA", "fr-FR", "ja-JP", "",
        ] {
            assert_eq!(resolve(tag), Language::English, "{tag}");
        }
    }

    #[test]
    fn catalogs_load_and_format() {
        let tr = Strings::from_json(Language::Turkish, SAMPLE_TR).unwrap();
        let en = Strings::from_json(Language::English, SAMPLE_EN).unwrap();
        assert_eq!(tr.format("greet", &["Ömer"]), "Merhaba Ömer");
        assert_eq!(en.format("greet", &["Ömer"]), "Hello Ömer");
        assert_eq!(tr.get("missing.key"), "missing.key");
        assert_eq!(tr.len(), 2);
    }

    #[test]
    fn catalog_parity_is_enforced() {
        let tr = Strings::from_json(Language::Turkish, SAMPLE_TR).unwrap();
        let en = Strings::from_json(Language::English, SAMPLE_EN).unwrap();
        assert!(missing_keys(&tr, &en).is_empty());
        assert!(missing_keys(&en, &tr).is_empty());
    }

    #[test]
    fn rejects_malformed_catalog() {
        assert!(Strings::from_json(Language::English, "[1,2,3]").is_err());
    }

    #[test]
    fn merge_keeps_fallback_keys_and_prefers_selected() {
        let tr = Strings::from_json(Language::Turkish, r#"{"a":"bir","b":"iki"}"#).unwrap();
        let en = Strings::from_json(Language::English, r#"{"a":"one","c":"three"}"#).unwrap();
        let merged = tr.merged_with(&en);
        assert_eq!(merged.language(), Language::Turkish);
        assert_eq!(merged.get("a"), "bir");
        assert_eq!(merged.get("b"), "iki");
        assert_eq!(merged.get("c"), "three");
        assert_eq!(merged.len(), 3);
    }
}
