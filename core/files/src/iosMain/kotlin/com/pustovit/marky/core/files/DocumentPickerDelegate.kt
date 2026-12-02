package com.pustovit.marky.core.files

import platform.Foundation.NSURL
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.darwin.NSObject

internal class DocumentPickerDelegate : NSObject(), UIDocumentPickerDelegateProtocol {
    var onPick: (List<NSURL>) -> Unit = {}
    var onCancel: () -> Unit = {}

    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>,
    ) {
        onPick(didPickDocumentsAtURLs.mapNotNull { it as? NSURL })
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        onCancel()
    }
}
