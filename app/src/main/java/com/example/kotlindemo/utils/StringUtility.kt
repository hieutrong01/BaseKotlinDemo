package com.vnp.myvinaphone.activities.uiv3.utils

object StringUtility {
    fun takeTwoLastWord(string:String):String{
        val words = string.split(" ")
        val lastTwoWords = words.takeLast(2)
        val formattedName = lastTwoWords.joinToString(" ")
        return formattedName
    }
}