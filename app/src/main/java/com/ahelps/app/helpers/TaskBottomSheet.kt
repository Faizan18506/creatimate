package com.ahelps.app.helpers

import android.app.Activity
import com.ahelps.app.R
import com.ahelps.app.databinding.BottomSheetTaskBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

class TaskBottomSheet(val activity: Activity) {

    fun showTaskSheet(taskId: Int, title: String, callback: (prompt: String) -> Unit) {

        val dialogBinding = BottomSheetTaskBinding.inflate(activity.layoutInflater)
        val taskBottomSheet = BottomSheetDialog(activity, R.style.BottomSheetDialogStyle)
        taskBottomSheet.setCancelable(true)
        taskBottomSheet.setContentView(dialogBinding.root)
        taskBottomSheet.show()

        dialogBinding.tvTitle.text = title
        dialogBinding.tvDesc.text = getDescForTask(taskId)
        dialogBinding.btnDelete.setOnClickListener {
            if (dialogBinding.etPrompt.text.toString().trim().isNotEmpty()) {
                taskBottomSheet.dismiss()
                callback(getFinalPrompt(taskId, dialogBinding.etPrompt.text.toString()))

            } else {
                dialogBinding.etPrompt.error = activity.getString(R.string.please_add_your_input_here)
            }
        }


    }

    private fun getDescForTask(id: Int): String {
        return when (id) {
            1 -> "What is the topic of your email?"
            2 -> "What is the subject of your application"
            3 -> "What is this job interview for?"
            4 -> "Paste your data"
            5 -> "Paste the text for translation here"

            6 -> "What is the topic of your assignment?"
            7 -> "What is your subject and topic?"
            8 -> "What are your current skills/education "
            9 -> "What kind of tips do you need?"
            10 -> "Which topic should i recommend you about?"

            11 -> "What is the topic for this caption?"
            12 -> "What is the agenda you want to engage audience for?"
            13 -> "Describe your possible scenarios for content"
            14 -> "what is your post about?"
            15 -> "What is the topic for hashtags?"
            16 -> "What is the title of your video?"

            17 -> "What are the most stressful things that you have to face"
            18 -> "Describe if u wish to gain or loose weight?"
            19 -> "How can i help you?"
            20 -> "What is your fitness goal?"
            21 -> "Which body muscles do you want to train?"

            22 -> "What kind of help you need for your pet?"
            23 -> "What kind of psychological help do you need with your pet?"
            24 -> "What kind of first-aid help do you need with your pet?"

            25 -> "What ingredients/ideas do you have?"
            26 -> "Which ingredient's substitute are you looking for?"
            27 -> "What is your special occasion?"

            else -> "What is the topic of this task.."
        }
    }


    private fun getFinalPrompt(id: Int, input: String): String {
        return when (id) {
            1 -> "Write an email about $input"
            2 -> "Write a letter about $input"
            3 -> "Write a job description about $input"
            4 -> "Proof read this text and find out any mistakes: $input"
            5 -> "Translate this text: $input"

            6 -> "Write an assignment about $input"
            7 -> "Help me get prepared for $input exam"
            8 -> "Need a counsel for joining $input career"
            9 -> "Needs tips for studying $input subject"
            10 -> "Need educational content about $input"

            11 -> "Write compelling caption about $input"
            12 -> "Write audience engagement strategies about $input"
            13 -> "Tell me some possible video ideas about $input"
            14 -> "Write an engaging post about $input"
            15 -> "Write trendy hashtags about $input"
            16 -> "Write a script for video about $input"

            17->"Write stress management tips for this routine :$input"
            18->"Tell weight management tips for $input"
            19->"Give some health education about $input"
            20->"Tell me some workout plans for $input"
            21->"Recommend some exercises for $input"

            22->"Provide pet care tips regarding this query: $input"
            23->"As professional Pet Psychologist, help with this query: $input"
            24->"As professional Veterinarian, provide first aid regarding this query: $input"

            25->"Provide recipe suggestions regarding these ingredients: $input"
            26->"Provide Ingredient Substitutions for $input"
            27->"Provide suggestions for Special Occasions recipes like $input"

            else -> "Ask me what to write about what topic"
        }
    }
}