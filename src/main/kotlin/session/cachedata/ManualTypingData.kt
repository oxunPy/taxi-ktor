package com.example.session.cachedata

import java.util.Date

class ManualTypingData {
    var seqTypos = mutableListOf<String>()
    var editDate: Date = Date()
    var lastCommand: String? = "/start"
}