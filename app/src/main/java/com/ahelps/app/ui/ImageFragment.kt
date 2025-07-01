package com.ahelps.app.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.ahelps.app.BaseFragment
import com.ahelps.app.MainActivity
import com.ahelps.app.R
import com.ahelps.app.databinding.FragmentArtBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ImageFragment : BaseFragment() {
    private lateinit var binding: FragmentArtBinding
    private var mRootView: ViewGroup? = null
    private var mIsFirstLoad = false
    private var size: String = "256x256"
    var style: String = "realistic"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        if (mRootView == null) {
            binding = FragmentArtBinding.inflate(layoutInflater)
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
            initClicks()

        }
    }

    private fun initClicks() {

        binding.s1.setOnClickListener {
            changeStyles(1)
            style = "realistic"
        }
        binding.s2.setOnClickListener {
            changeStyles(2)
            style = "anime"
        }
        binding.s3.setOnClickListener {
            changeStyles(3)
            style = "disney"
        }
        binding.s4.setOnClickListener {
            changeStyles(4)
            style = "rpg"
        }
        binding.s5.setOnClickListener {
            changeStyles(5)
            style = "creative"
        }
        binding.s6.setOnClickListener {
            changeStyles(6)
            style = "fantasy"
        }
        binding.s7.setOnClickListener {
            changeStyles(7)
            style = "portrait"
        }
        binding.s8.setOnClickListener {
            changeStyles(8)
            style = "dream shape"
        }
        binding.s9.setOnClickListener {
            changeStyles(9)
            style = "cartoon"
        }

        binding.size256.setOnClickListener {
            changeSize(1)
            size = "256x256"
        }
        binding.size512.setOnClickListener {
            changeSize(2)
            size = "512x512"
        }
        binding.size1024.setOnClickListener {
            changeSize(3)
            size = "1024x1024"
        }


        binding.generateBtn.setOnClickListener {
            if (binding.promptEt.text.trim().toString().isNotEmpty()) {
                Log.i("sdkfbdaf", "initClicks: ${(requireActivity() as MainActivity).getImagesCount()}")
                if ((requireActivity() as MainActivity).getImagesCount() > 0) {
                    val bundle = Bundle()
                    bundle.putString("prompt", binding.promptEt.text.toString())
                    bundle.putString("size", size)
                    bundle.putString("style", style)
                    navigateToFragment(
                        R.id.artResultFragment,
                        R.id.action_mainFragment_to_artResultFragment,
                        bundle
                    )
                } else {
                    findNavController().navigate(R.id.action_mainFragment_to_premiumFragment)
                }
            } else {
                binding.promptEt.error = getString(R.string.add_prompt_here)
            }
        }
    }

    private fun changeStyles(style: Int) {
        binding.s1.setBackgroundResource(R.drawable.border_art_style)
        binding.s2.setBackgroundResource(R.drawable.border_art_style)
        binding.s3.setBackgroundResource(R.drawable.border_art_style)
        binding.s4.setBackgroundResource(R.drawable.border_art_style)
        binding.s5.setBackgroundResource(R.drawable.border_art_style)
        binding.s6.setBackgroundResource(R.drawable.border_art_style)
        binding.s7.setBackgroundResource(R.drawable.border_art_style)
        binding.s8.setBackgroundResource(R.drawable.border_art_style)
        binding.s9.setBackgroundResource(R.drawable.border_art_style)
        when (style) {
            1 -> {
                binding.s1.setBackgroundResource(R.drawable.border_style_select)
            }

            2 -> {

                binding.s2.setBackgroundResource(R.drawable.border_style_select)

            }

            3 -> {

                binding.s3.setBackgroundResource(R.drawable.border_style_select)
            }

            4 -> {
                binding.s4.setBackgroundResource(R.drawable.border_style_select)

            }

            5 -> {
                binding.s5.setBackgroundResource(R.drawable.border_style_select)

            }

            6 -> {
                binding.s6.setBackgroundResource(R.drawable.border_style_select)

            }

            7 -> {
                binding.s7.setBackgroundResource(R.drawable.border_style_select)

            }

            8 -> {
                binding.s8.setBackgroundResource(R.drawable.border_style_select)

            }

            9 -> {
                binding.s9.setBackgroundResource(R.drawable.border_style_select)

            }
        }
    }

    private fun changeSize(size: Int) {
        binding.size256.background =
            ContextCompat.getDrawable(requireContext(), R.drawable.border_art_style)
        binding.size512.background =
            ContextCompat.getDrawable(requireContext(), R.drawable.border_art_style)
        binding.size1024.background =
            ContextCompat.getDrawable(requireContext(), R.drawable.border_art_style)
        when (size) {
            1 -> {
                binding.size256.background =
                    ContextCompat.getDrawable(requireContext(), R.drawable.border_style_select)

            }

            2 -> {
                binding.size512.background =
                    ContextCompat.getDrawable(requireContext(), R.drawable.border_style_select)

            }

            3 -> {

                binding.size1024.background =
                    ContextCompat.getDrawable(requireContext(), R.drawable.border_style_select)
            }
        }
    }
}