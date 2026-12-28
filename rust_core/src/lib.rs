use jni::objects::{JClass, JFloatArray};
use jni::sys::{jint, jlong, jstring};
use jni::JNIEnv;

fn dist(ax: f32, ay: f32, bx: f32, by: f32) -> f32 {
    ((ax - bx).powi(2) + (ay - by).powi(2)).sqrt()
}

fn resample(pts: &[(f32, f32)], n: usize) -> Vec<(f32, f32)> {
    if pts.len() < 2 {
        return pts.to_vec();
    }
    let mut segs = Vec::with_capacity(pts.len() - 1);
    let mut total = 0.0f32;
    for i in 1..pts.len() {
        let l = dist(pts[i - 1].0, pts[i - 1].1, pts[i].0, pts[i].1);
        segs.push(l);
        total += l;
    }
    if total < 1.0 {
        return vec![pts[0]];
    }
    let mut out = Vec::with_capacity(n + 1);
    for k in 0..=n {
        let target = (k as f32 / n as f32) * total;
        let mut acc = 0.0f32;
        for (i, &seg) in segs.iter().enumerate() {
            if acc + seg >= target || i == segs.len() - 1 {
                let t = if seg > 0.0 {
                    ((target - acc) / seg).clamp(0.0, 1.0)
                } else {
                    0.0
                };
                out.push((
                    pts[i].0 + (pts[i + 1].0 - pts[i].0) * t,
                    pts[i].1 + (pts[i + 1].1 - pts[i].1) * t,
                ));
                break;
            }
            acc += seg;
        }
    }
    out
}

fn flat_to_pairs(flat: &[f32]) -> Vec<(f32, f32)> {
    flat.chunks_exact(2).map(|c| (c[0], c[1])).collect()
}

/// Duolingo-style stroke evaluator: returns 0..100 (>= 45 snaps & auto-corrects).
#[no_mangle]
pub extern "system" fn Java_com_welcomejapanese_app_RustCore_checkStroke(
    env: JNIEnv,
    _class: JClass,
    user_arr: JFloatArray,
    guide_arr: JFloatArray,
) -> jint {
    let u_len = match env.get_array_length(&user_arr) { Ok(l) => l as usize, Err(_) => return -1 };
    let g_len = match env.get_array_length(&guide_arr) { Ok(l) => l as usize, Err(_) => return -1 };
    if u_len < 4 || g_len < 4 { return 0; }
    let mut u_buf = vec![0.0f32; u_len];
    let mut g_buf = vec![0.0f32; g_len];
    if env.get_float_array_region(&user_arr, 0, &mut u_buf).is_err() { return -1; }
    if env.get_float_array_region(&guide_arr, 0, &mut g_buf).is_err() { return -1; }

    let u_s = resample(&flat_to_pairs(&u_buf), 16);
    let g_s = resample(&flat_to_pairs(&g_buf), 16);
    if u_s.len() < 2 || g_s.len() < 2 { return 0; }

    let d_start = dist(u_s[0].0, u_s[0].1, g_s[0].0, g_s[0].1);
    let d_end = dist(
        u_s[u_s.len() - 1].0, u_s[u_s.len() - 1].1,
        g_s[g_s.len() - 1].0, g_s[g_s.len() - 1].1,
    );
    let cnt = u_s.len().min(g_s.len());
    let avg: f32 = (0..cnt).map(|i| dist(u_s[i].0, u_s[i].1, g_s[i].0, g_s[i].1)).sum::<f32>() / cnt as f32;

    if d_start < 68.0 && d_end < 78.0 && avg < 58.0 {
        (100.0 - avg * 0.9).clamp(50.0, 100.0) as jint
    } else {
        (40.0 - avg * 0.4).clamp(0.0, 39.0) as jint
    }
}

#[no_mangle]
pub extern "system" fn Java_com_welcomejapanese_app_RustCore_calcLevel(
    _env: JNIEnv,
    _class: JClass,
    xp: jint,
) -> jint {
    (xp.max(0) / 100) + 1
}

#[no_mangle]
pub extern "system" fn Java_com_welcomejapanese_app_RustCore_rankTier(
    env: JNIEnv,
    _class: JClass,
    xp: jint,
) -> jstring {
    let tier = match xp {
        0..=199 => "RANK D • Pemula",
        200..=599 => "RANK C • Pejuang",
        600..=1199 => "RANK B • Terampil",
        1200..=2499 => "RANK A • Mahir",
        _ => "RANK S • Master",
    };
    env.new_string(tier).map(|s| s.into_raw()).unwrap_or(std::ptr::null_mut())
}

/// Computes exact seconds remaining until the next scheduled leaderboard reset.
/// period: 0 = weekly (7d), 1 = monthly (30d cycle), 2 = season (90d cycle).
#[no_mangle]
pub extern "system" fn Java_com_welcomejapanese_app_RustCore_secondsUntilReset(
    _env: JNIEnv,
    _class: JClass,
    now_unix_sec: jlong,
    period: jint,
) -> jlong {
    let day = 86_400i64;
    let cycle = match period {
        0 => 7 * day,
        1 => 30 * day,
        _ => 90 * day,
    };
    let offset = if period == 0 { 3 * day } else { 0 }; // Align weekly reset to Monday 00:00 UTC
    let rem = (now_unix_sec + offset).rem_euclid(cycle);
    cycle - rem
}

#[no_mangle]
pub extern "system" fn Java_com_welcomejapanese_app_RustCore_engineStatus(
    env: JNIEnv,
    _class: JClass,
) -> jstring {
    env.new_string("Rust Core v2.0 • Native Active")
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}
