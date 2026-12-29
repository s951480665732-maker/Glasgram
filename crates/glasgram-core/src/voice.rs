//! Procedural offline WAV soundboard synthesizer & PCM voice FX DSP engine.

use std::f32::consts::PI;

pub const SAMPLE_RATE: u32 = 44100;

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum VoiceFxPreset {
    Normal,
    Chipmunk,
    DeepBass,
    Robot,
    Echo,
    Radio,
}

impl VoiceFxPreset {
    pub fn from_id(id: &str) -> Self {
        match id {
            "chipmunk" => Self::Chipmunk,
            "deep_bass" => Self::DeepBass,
            "robot" => Self::Robot,
            "echo" => Self::Echo,
            "radio" => Self::Radio,
            _ => Self::Normal,
        }
    }

    pub fn id(self) -> &'static str {
        match self {
            Self::Normal => "normal",
            Self::Chipmunk => "chipmunk",
            Self::DeepBass => "deep_bass",
            Self::Robot => "robot",
            Self::Echo => "echo",
            Self::Radio => "radio",
        }
    }

    pub fn title(self) -> &'static str {
        match self {
            Self::Normal => "Обычный",
            Self::Chipmunk => "Бурундук",
            Self::DeepBass => "Бас / Демон",
            Self::Robot => "Робот",
            Self::Echo => "Эхо / Зал",
            Self::Radio => "Рация",
        }
    }
}

pub const SOUNDS: &[(&str, &str, &str)] = &[
    ("vine_boom", "Бум!", "💥"),
    ("airhorn", "Горн", "📣"),
    ("ding", "Динь!", "🔔"),
    ("bruh", "Брух", "🗿"),
    ("swoosh", "Свист", "💨"),
    ("level_up", "Апгрейд", "✨"),
    ("sad_trombone", "Фейл", "🎺"),
    ("aero_chime", "Aero Chime", "💧"),
];

pub fn apply_voice_fx(input: &[i16], sample_rate: u32, preset: VoiceFxPreset) -> Vec<i16> {
    if preset == VoiceFxPreset::Normal || input.is_empty() {
        return input.to_vec();
    }
    let pitch = match preset {
        VoiceFxPreset::Chipmunk => 1.48_f32,
        VoiceFxPreset::DeepBass => 0.68_f32,
        _ => 1.0_f32,
    };

    let resampled: Vec<i16> = if (pitch - 1.0).abs() > f32::EPSILON {
        let out_len = ((input.len() as f32) / pitch).max(1.0) as usize;
        (0..out_len)
            .map(|i| {
                let src = i as f32 * pitch;
                let idx = (src as usize).min(input.len() - 1);
                let next = (idx + 1).min(input.len() - 1);
                let frac = src - idx as f32;
                (input[idx] as f32 * (1.0 - frac) + input[next] as f32 * frac) as i16
            })
            .collect()
    } else {
        input.to_vec()
    };

    let echo_samples = if preset == VoiceFxPreset::Echo {
        (sample_rate as usize * 210) / 1000
    } else {
        0
    };

    let mut out = vec![0i16; resampled.len()];
    let mut prev = 0.0_f32;
    for i in 0..resampled.len() {
        let mut s = resampled[i] as f32 / 32768.0;
        match preset {
            VoiceFxPreset::Robot => {
                let carrier = (2.0 * PI * 115.0 * i as f32 / sample_rate as f32).sin();
                s = (s * (0.45 + 0.55 * carrier) * 1.3).tanh();
            }
            VoiceFxPreset::DeepBass => {
                s = (s * 1.8).tanh();
            }
            VoiceFxPreset::Echo => {
                if echo_samples > 0 && i >= echo_samples {
                    s += (out[i - echo_samples] as f32 / 32768.0) * 0.42;
                }
            }
            VoiceFxPreset::Radio => {
                prev = prev * 0.55 + s * 0.45;
                s = (prev * 2.4).tanh();
            }
            _ => {}
        }
        out[i] = (s.clamp(-1.0, 1.0) * 32767.0) as i16;
    }
    out
}

pub fn synthesize_sfx_wav(id: &str) -> Option<Vec<u8>> {
    let pcm = match id {
        "vine_boom" => gen(0.75, |t| {
            let f = 140.0 * (-t * 4.5).exp() + 38.0;
            (2.0 * PI * f * t).sin() * (-t * 3.8).exp()
        }),
        "airhorn" => gen(0.60, |t| {
            let env = (1.0 - (-t * 40.0).exp()) * (-t * 1.4).exp();
            ((2.0 * PI * 440.0 * t).sin()
                + 0.6 * (2.0 * PI * 554.0 * t).sin()
                + 0.5 * (2.0 * PI * 659.0 * t).sin())
                * 0.45
                * env
        }),
        "ding" => gen(0.65, |t| {
            ((2.0 * PI * 1318.5 * t).sin() + 0.4 * (2.0 * PI * 2637.0 * t).sin())
                * 0.7
                * (-t * 5.2).exp()
        }),
        "bruh" => gen(0.55, |t| {
            let f = 155.0 - 65.0 * (t / 0.55);
            (2.0 * PI * f * t).sin() * 0.9 * (-t * 3.2).exp()
        }),
        "swoosh" => gen(0.35, |t| {
            let f = 220.0 + 1800.0 * (t / 0.35);
            let env = (PI * (t / 0.35)).sin();
            (2.0 * PI * f * t).sin() * 0.6 * env
        }),
        "level_up" => gen(0.55, |t| {
            let f = if t < 0.14 { 523.25 } else if t < 0.28 { 659.25 } else { 783.99 };
            (2.0 * PI * f * t).sin() * 0.75 * (-(t % 0.14) * 5.0).exp()
        }),
        "sad_trombone" => gen(1.10, |t| {
            let f = if t < 0.25 {
                293.66
            } else if t < 0.50 {
                277.18
            } else if t < 0.75 {
                261.63
            } else {
                246.94 - (t - 0.75) * 28.0
            };
            ((2.0 * PI * f * t).sin() + 0.35 * (4.0 * PI * f * t).sin()) * 0.65 * (-t * 1.1).exp()
        }),
        "aero_chime" => gen(0.95, |t| {
            let n1 = (2.0 * PI * 587.33 * t).sin() * (-t * 3.2).exp();
            let n2 = if t > 0.12 {
                (2.0 * PI * 880.0 * (t - 0.12)).sin() * (-(t - 0.12) * 3.5).exp()
            } else {
                0.0
            };
            let n3 = if t > 0.24 {
                (2.0 * PI * 1174.66 * (t - 0.24)).sin() * (-(t - 0.24) * 3.8).exp()
            } else {
                0.0
            };
            (n1 + n2 + n3) * 0.45
        }),
        _ => return None,
    };
    Some(encode_wav_pcm16(&pcm, SAMPLE_RATE))
}

fn gen<F: Fn(f32) -> f32>(duration_sec: f32, f: F) -> Vec<i16> {
    let n = (SAMPLE_RATE as f32 * duration_sec) as usize;
    (0..n)
        .map(|i| (f(i as f32 / SAMPLE_RATE as f32).clamp(-1.0, 1.0) * 32000.0) as i16)
        .collect()
}

pub fn encode_wav_pcm16(pcm: &[i16], sample_rate: u32) -> Vec<u8> {
    let data_len = (pcm.len() * 2) as u32;
    let mut buf = Vec::with_capacity(44 + data_len as usize);
    buf.extend_from_slice(b"RIFF");
    buf.extend_from_slice(&(36 + data_len).to_le_bytes());
    buf.extend_from_slice(b"WAVEfmt ");
    buf.extend_from_slice(&16u32.to_le_bytes());
    buf.extend_from_slice(&1u16.to_le_bytes());
    buf.extend_from_slice(&1u16.to_le_bytes());
    buf.extend_from_slice(&sample_rate.to_le_bytes());
    buf.extend_from_slice(&(sample_rate * 2).to_le_bytes());
    buf.extend_from_slice(&2u16.to_le_bytes());
    buf.extend_from_slice(&16u16.to_le_bytes());
    buf.extend_from_slice(b"data");
    buf.extend_from_slice(&data_len.to_le_bytes());
    for &sample in pcm {
        buf.extend_from_slice(&sample.to_le_bytes());
    }
    buf
}
