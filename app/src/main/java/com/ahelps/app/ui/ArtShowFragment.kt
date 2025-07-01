package com.ahelps.app.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.ahelps.app.BaseFragment
import com.ahelps.app.MainActivity
import com.ahelps.app.R
import com.ahelps.app.api.helpers.NetworkResult
import com.ahelps.app.api.model.ArtRequest
import com.ahelps.app.classes.MainViewModel
import com.ahelps.app.databinding.FragmentArtResultBinding
import com.ahelps.app.databinding.PermissionDialogBindingBinding
import com.ahelps.app.helpers.Constants
import com.ahelps.app.helpers.Constants.hide
import com.ahelps.app.helpers.Constants.show
import com.ahelps.app.helpers.Extensions.myToast
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class ArtShowFragment : BaseFragment() {
    private lateinit var binding: FragmentArtResultBinding
    private var mRootView: ViewGroup? = null
    private var mIsFirstLoad = false
    private val mainViewModel: MainViewModel by activityViewModels()
    private var isDownloading = false
    private var prompt = ""
    var size = "256x256"
    var style = "realistic"
    private var imageUrl = ""


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        if (mRootView == null) {
            binding = FragmentArtResultBinding.inflate(layoutInflater)
            mRootView = binding.root
            mIsFirstLoad = true
        } else {
            mIsFirstLoad = false
        }
        return mRootView as ViewGroup
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (mIsFirstLoad) {
            initArguments()
            initClicks()
        }
    }

    private fun initArguments() {

        arguments?.getString("size")?.let {
            if (it.isNotEmpty()) {
                size = it
            }
        }
        arguments?.getString("style")?.let {
            if (it.isNotEmpty()) {
                style = it
            }
        }
        arguments?.getString("prompt")?.let {
            prompt = it
            getImagesForPrompt(prompt, size)
        } ?: kotlin.run {
            myToast(getString(R.string.some_error_occurred_please_try_again))
            findNavController().popBackStack()
        }

        observeImageResponse()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun initClicks() {

        binding.promptEt.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable) {}
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (s.toString() != prompt) {
                    binding.generateTv.text = getString(R.string.generate_more)
                } else if (s.toString() == prompt) {
                    binding.generateTv.text = getString(R.string.re_generate)
                }
            }
        })

        binding.generateBtn.setOnClickListener {
            if (binding.promptEt.text.trim().isNotEmpty()) {
                if ((requireActivity() as MainActivity).getImagesCount() > 0) {
                    prompt = binding.promptEt.text.toString()
                    getImagesForPrompt(prompt, size)
                } else {
                    navigateToFragment(R.id.premiumFragment, null)
//                    (requireActivity() as MainActivity).showRewardDialog(true)
                }
            } else {
                binding.promptEt.error = getString(R.string.add_prompt_here)
            }
        }
        binding.saveBtn.setOnClickListener {
            if (hasPermission()) {
                if (!isDownloading) {
//                    isDownloading = true
//                    showSnackBar(getString(R.string.downloading))
//                    (requireActivity() as MainActivity).downloadImage(imageUrl) {
//                        isDownloading = false
//                    }
                }
            } else {
                showReadWritePermissionDialog()
            }

        }
    }

    private fun isRtl(context: Context): Boolean {
        return context.resources.configuration.layoutDirection == ViewCompat.LAYOUT_DIRECTION_RTL
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun getImagesForPrompt(prompt: String, size: String) {
        arguments?.clear()
        mainViewModel.getImageResponse(
            this@ArtShowFragment,
            Constants.apiAuthenticationThree,
            ArtRequest("$prompt $style ,high detailed, photorealism, hyper-HD, 8k, ultra-wide photo, photography, cinematic lighting, cinematic, long exposure", 1, size)
        )
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observeImageResponse() {
        mainViewModel.imageResponse.observe(viewLifecycleOwner) {
            when (it) {
                is NetworkResult.Success -> {
                    binding.allViews.show()
                    binding.loader.hide()
                    binding.lottie.pauseAnimation()
                    (requireActivity() as MainActivity).deductImageCount()
                    if (!it.data.isNullOrEmpty()) {
                        imageUrl = it.data[0].url
                    }
                    Glide.with(requireContext()).load(imageUrl).placeholder(R.color.gray).into(binding.resultImg)
                    binding.promptEt.setText(prompt)
                    binding.generateTv.text = getString(R.string.re_generate)

                }

                is NetworkResult.Loading -> {
                    binding.allViews.hide()
                    binding.loader.show()
                    binding.lottie.playAnimation()

                }

                is NetworkResult.Error -> {
                    findNavController().popBackStack()
                    myToast(getString(R.string.some_error_occurred_please_try_again))
                }

                else -> {}
            }
        }
    }

    private fun showSnackBar(text: String) {
        try {
            val sb = Snackbar.make(binding.root, text, Snackbar.LENGTH_SHORT)
                .setAction(getString(R.string.okay)) {}
            sb.setBackgroundTint(ContextCompat.getColor(requireContext(), R.color.white))
            sb.setActionTextColor(ContextCompat.getColor(requireContext(), R.color.buttonColor))
            sb.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
            val view2: View = sb.view
            val tv =
                view2.findViewById<View>(com.google.android.material.R.id.snackbar_text) as TextView
            tv.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(com.intuit.sdp.R.dimen._12sdp)
            )
            tv.typeface = ResourcesCompat.getFont(requireContext(), R.font.poppins_medium)
            sb.show()
        } catch (_: Exception) {
        }
    }

    private val statusFolderPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            var once = false
            permissions.entries.forEach {
                val isGranted = it.value
                if (isGranted) {
//                    if (!once) {
//                        isDownloading = true
//                        showSnackBar(getString(R.string.downloading))
//                        (requireActivity() as MainActivity).downloadImage(imageUrl) {
//                            isDownloading = false
//                        }
//                        once = true
//                    }
                } else {
                    if (ActivityCompat.shouldShowRequestPermissionRationale(
                            requireActivity(),
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        )
                    ) {
                        //
                    } else {
                        permanentlyDeniedPermission()
                    }
                }
            }
        }

    private fun permanentlyDeniedPermission() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.allow_permission))
            .setMessage(getString(R.string.we_need_this_permission_to_download_images))
            .setPositiveButton("Allow") { dialog, _ ->
                dialog.dismiss()
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", requireActivity().packageName, null)
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }.setNegativeButton("Dismiss", null).show()
    }


    private fun hasPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val result1 = ContextCompat.checkSelfPermission(
                requireActivity(),
                Manifest.permission.READ_MEDIA_IMAGES
            )
            result1 == PackageManager.PERMISSION_GRANTED
        } else {
            val result1 = ContextCompat.checkSelfPermission(
                requireActivity(),
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
            return result1 == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun showReadWritePermissionDialog() {
        val popUpBinding: PermissionDialogBindingBinding =
            PermissionDialogBindingBinding.inflate(layoutInflater)
        val builder: AlertDialog.Builder =
            AlertDialog.Builder(requireContext(),R.style.CustomAlertDialog).setView(popUpBinding.root)
        val confirmDltAlertDialog = builder.create()
        confirmDltAlertDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        confirmDltAlertDialog.setCancelable(true)
        confirmDltAlertDialog.show()

        popUpBinding.btnDelete.setOnClickListener {
            confirmDltAlertDialog.dismiss()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                statusFolderPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.READ_MEDIA_IMAGES
//                        ,
//                        Manifest.permission.READ_MEDIA_VIDEO
                    )
                )
            } else {
                statusFolderPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                )
            }
        }
        popUpBinding.btnCancel.setOnClickListener {
            confirmDltAlertDialog.dismiss()
            myToast("Cannot download with out permission")
        }
    }

}