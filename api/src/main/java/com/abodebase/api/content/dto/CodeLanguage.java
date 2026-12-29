package com.abodebase.api.content.dto;

/**
 * The languages a code block can be written in. Stored by name, so adding
 * one anywhere in the list never changes saved blocks. Kept here rather than
 * in a CHECK, so adding a language needs no migration.
 */
public enum CodeLanguage {
    JAVA,
    JAVASCRIPT,
    TYPESCRIPT,
    SQL,
    HTML,
    CSS,
    PYTHON,
    BASH
}
