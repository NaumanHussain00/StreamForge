package com.streamforge.contentservice.entity;

/**
 * Tracks the video processing lifecycle.
 *
 * Flow:
 * PENDING → UPLOADED → ENCODING → ENCODED → READY
 *                                          → FAILED
 */

public enum VideoStatus {
    PENDING,
    UPLOADED,
    ENCODING,
    ENCODED,
    READY,
    FAILED
}