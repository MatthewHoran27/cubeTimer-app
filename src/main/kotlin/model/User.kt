package model

data class User(
    var id: Int,
    var username: String,
    var passcode: Int,
    var country: String,
    var isActive: Boolean,
)
