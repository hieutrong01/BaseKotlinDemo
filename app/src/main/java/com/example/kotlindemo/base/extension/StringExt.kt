package com.example.kotlindemo.base.extension

fun CharSequence?.replaceNonDigit(): String {
    if (this == null) return ""
    return this.replace(Regex("\\D"), "")
}

fun CharSequence?.isGmail(): Boolean {
    if (this == null) return false
    val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    return emailRegex.matches(this)
}

fun CharSequence?.cutStringGmail(length: Int): CharSequence {
    if (this == null) return ""
    return this.substring(0, 15) + "..."
}

fun CharSequence?.addCountryCode(): String {
    if (this == null) return ""
    return when {
        this.length > 9 && this.startsWith("0") -> "84" + this.substring(1)
        this.length > 9 && this.startsWith("0084") -> this.substring(2)
        this.length > 9 && this.startsWith("+84") -> this.substring(1)
        this.length > 9 -> this.toString()
        else -> "84$this"
    }
}

fun CharSequence?.convertPhoneToFormat(): String {
    if (this.isNullOrEmpty()) return ""

    val length = this.length
    val (prefix, second, _) = if (this.startsWith("84")) Triple(5, 8, 5) else Triple(4, 7, 4)

    return when {
        length <= prefix -> this.toString()
        length <= second -> "${this.substring(0, prefix)} ${this.substring(prefix)}"
        else -> "${this.substring(0, prefix)} ${this.substring(prefix, second)} ${this.substring(second)}"
    }
}

fun CharSequence?.removeCountryCode(): String {
    if (this.isNullOrEmpty()) return ""
    return when {
        this.startsWith("84") -> "0" + this.substring(2)
        this.startsWith("+84") -> "0" + this.substring(3)
        this.startsWith("0084") -> "0" + this.substring(4)
        this.length == 9 -> "0$this"
        else -> this.toString()
    }
}

