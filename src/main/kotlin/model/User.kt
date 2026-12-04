package model

/**
 * Represents a registered user in the system.
 *
 * @property id The unique sequential identifier for the user.
 * @property username The unique display and login name of the user.
 * @property passcode The numeric passcode used for authenticating the user.
 * @property country The user's country of residence.
 * @property isActive Indicates whether the user account is currently active.
 */
data class User(
    var id: Int,
    var username: String,
    var passcode: Int,
    var country: String,
    var isActive: Boolean,
)
