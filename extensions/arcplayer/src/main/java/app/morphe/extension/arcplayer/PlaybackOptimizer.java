/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.arcplayer;

import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import java.lang.reflect.Method;

/**
 * Tunes IjkMediaPlayer options on creation to reduce frame drops, buffer starvation,
 * and software-decode stuttering on high-bitrate 1080p/4K videos.
 */
@SuppressWarnings("unused")
public final class PlaybackOptimizer {

    private static final int OPT_CATEGORY_FORMAT = 1;
    private static final int OPT_CATEGORY_CODEC = 2;
    private static final int OPT_CATEGORY_PLAYER = 4;

    private PlaybackOptimizer() {
    }

    public static void configure(Object ijkMediaPlayer) {
        if (ijkMediaPlayer == null) {
            return;
        }
        try {
            Method setOpt = ijkMediaPlayer.getClass().getDeclaredMethod(
                    "_setOption", int.class, String.class, long.class);
            setOpt.setAccessible(true);

            // Allow up to 5 frames of A/V drift before dropping to avoid micro-stutters.
            setOpt.invoke(ijkMediaPlayer, OPT_CATEGORY_PLAYER, "framedrop", 5L);

            // Enable hardware MediaCodec for H.264/HEVC and smooth frame sync.
            setOpt.invoke(ijkMediaPlayer, OPT_CATEGORY_PLAYER, "mediacodec-hevc", 1L);
            setOpt.invoke(ijkMediaPlayer, OPT_CATEGORY_PLAYER, "mediacodec-sync", 1L);

            // Larger read-ahead buffer: 32 MB on <6 GB RAM devices, 64 MB on 6 GB+ RAM devices.
            // Leave min-frames at ijkplayer's default (50000) so pre-reading can fill max-buffer-size.
            long bufferBytes = getTotalRamBytes() < (5L * 1024L * 1024L * 1024L)
                    ? (32L * 1024L * 1024L)
                    : (64L * 1024L * 1024L);
            setOpt.invoke(ijkMediaPlayer, OPT_CATEGORY_PLAYER, "max-buffer-size", bufferBytes);

            // Accurate seeking & fast multi-threaded software fallback.
            setOpt.invoke(ijkMediaPlayer, OPT_CATEGORY_PLAYER, "enable-accurate-seek", 1L);
            setOpt.invoke(ijkMediaPlayer, OPT_CATEGORY_CODEC, "threads", 0L);
            setOpt.invoke(ijkMediaPlayer, OPT_CATEGORY_CODEC, "fast", 1L);

            // Enable HTTP range support for smoother network/stream seeking.
            setOpt.invoke(ijkMediaPlayer, OPT_CATEGORY_FORMAT, "http-detect-range-support", 1L);
        } catch (Throwable ignored) {
        }
    }

    private static long getTotalRamBytes() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object appObj = at.getMethod("currentApplication").invoke(null);
            if (appObj instanceof Application) {
                ActivityManager am = (ActivityManager) ((Application) appObj)
                        .getSystemService(Context.ACTIVITY_SERVICE);
                if (am != null) {
                    ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
                    am.getMemoryInfo(mi);
                    return mi.totalMem;
                }
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }
}
