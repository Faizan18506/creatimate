package com.ahelps.app.ads

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import android.widget.TextView
import com.ahelps.app.R

object Loading {

    private var dialog: Dialog? = null

    fun showLoadingDialog(context: Activity,title:String?) {
        if (!context.isFinishing && !context.isDestroyed) {
            dialog = Dialog(context)
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog?.setCancelable(false)
            dialog?.setContentView(R.layout.loading_ad)
            val textView = dialog?.findViewById<TextView>(R.id.progress_text)
            if (title!=null) {
                textView?.text = title
            }
            dialog?.show()
        }
    }

    fun hideLoadingDialog(activity: Activity) {
        try {
            if (!activity.isFinishing && !activity.isDestroyed && dialog != null) {
                dialog?.dismiss()
            }
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }
    }
}