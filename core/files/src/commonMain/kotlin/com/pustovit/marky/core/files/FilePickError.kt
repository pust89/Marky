package com.pustovit.marky.core.files

import com.pustovit.marky.core.domain.Error

enum class FilePickError : Error {
    /** The system file picker could not be opened. */
    Unavailable,

    /** The user picked a file, and reading it failed. */
    ReadFailed,
}
