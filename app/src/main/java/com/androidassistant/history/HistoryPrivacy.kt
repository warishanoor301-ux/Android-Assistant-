package com.androidassistant.history

/** Reduces accidental storage of digit sequences; it is not a guarantee that text is non-sensitive. */
fun redactDigitSequences(text: String): String = text.replace(Regex("\\+?[0-9][0-9 ()-]{2,}"), "[number]")
