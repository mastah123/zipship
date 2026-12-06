package com.zipship.app.git

/** Who commits are attributed to. */
data class GitIdentity(val name: String, val email: String) {
    companion object {
        val DEFAULT = GitIdentity("ZipShip", "zipship@localhost")

        /** GitHub's private no-reply address, which never exposes the account's real email. */
        fun forAccount(login: String, id: Long) = GitIdentity(login, "$id+$login@users.noreply.github.com")
    }
}
