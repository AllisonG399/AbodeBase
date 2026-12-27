package com.abodebase.api.content.dto;

/**
 * The seven learning areas. A value the API sends and receives, so it lives
 * with the DTOs; controllers may use it, and the Lesson entity stores it.
 */
public enum Area {
    FRONT_END,
    BACK_END,
    DATABASES,
    MOBILE,
    SOFTWARE_ENGINEERING,
    SECURITY,
    DEVOPS_TOOLS
}
