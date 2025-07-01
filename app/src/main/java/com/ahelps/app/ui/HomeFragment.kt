package com.ahelps.app.ui

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
//import com.google.android.gms.ads.AdListener
//import com.google.android.gms.ads.AdRequest
//import com.google.android.gms.ads.AdSize
//import com.google.android.gms.ads.AdView
//import com.google.android.gms.ads.LoadAdError
import com.ahelps.app.BaseFragment
import com.ahelps.app.R
import com.ahelps.app.adapters.TaskAdapter
import com.ahelps.app.databinding.FragmentHomeBinding
import com.ahelps.app.helpers.BillingUtil
import com.ahelps.app.helpers.Extensions.isDarkThemeOn
import com.ahelps.app.helpers.Extensions.myVisibility
import com.ahelps.app.helpers.TaskBottomSheet
import com.ahelps.app.model.TaskModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class HomeFragment : BaseFragment() {

    lateinit var binding: FragmentHomeBinding
    private lateinit var taskAdapter: TaskAdapter
    private val list1: ArrayList<TaskModel> by lazy { arrayListOf() }
    private val list2: ArrayList<TaskModel> by lazy { arrayListOf() }
    private val list3: ArrayList<TaskModel> by lazy { arrayListOf() }
    private val list4: ArrayList<TaskModel> by lazy { arrayListOf() }
    private val list5: ArrayList<TaskModel> by lazy { arrayListOf() }
    private val list6: ArrayList<TaskModel> by lazy { arrayListOf() }
    private val list7: ArrayList<TaskModel> by lazy { arrayListOf() }
    private var mRootView: ViewGroup? = null
    private var mIsFirstLoad = false
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        if (mRootView == null) {
            binding = FragmentHomeBinding.inflate(layoutInflater)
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
            activity?.let {
                if (!BillingUtil(it).isPremium()) {
                    binding.containerCollapsable.myVisibility(true)
                    loadBanner(it, binding.containerCollapsable, binding.admobContainerCollapsable, getString(R.string.banner_all))
                }
            }
            lifecycleScope.launch(Dispatchers.IO) {
                addList2()
                addList3()
                addList4()
                addList5()
                addList6()
                addList7()
                addList1()
                withContext(Dispatchers.Main){
                    setUpAdapter()
                }
            }

            chipsClicks()

            binding.chip1.setOnClickListener {
                taskAdapter.differ.submitList(list1)
            }
            binding.chip2.setOnClickListener {
                taskAdapter.differ.submitList(list2)
            }
            binding.chip3.setOnClickListener {
                taskAdapter.differ.submitList(list3)
            }
            binding.chip4.setOnClickListener {
                taskAdapter.differ.submitList(list4)
            }


        }
    }


    private fun chipsClicks() {
        binding.chip1.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.chip1.setChipBackgroundColorResource(R.color.buttonColor)
                if (!requireContext().isDarkThemeOn()) {
                    binding.chip1.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.white
                        )
                    )
                }
                taskAdapter.differ.submitList(list1)
            } else {
                binding.chip1.setChipBackgroundColorResource(R.color.chipBackgroundColor)
                binding.chip1.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.textColor
                    )
                )
            }
        }
        binding.chip2.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.chip2.setChipBackgroundColorResource(R.color.buttonColor)
                if (!requireContext().isDarkThemeOn()) {
                    binding.chip2.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.white
                        )
                    )
                }
                taskAdapter.differ.submitList(list2)
            } else {
                binding.chip2.setChipBackgroundColorResource(R.color.chipBackgroundColor)
                binding.chip2.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.textColor
                    )
                )
            }
        }
        binding.chip3.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.chip3.setChipBackgroundColorResource(R.color.buttonColor)
                if (!requireContext().isDarkThemeOn()) {
                    binding.chip3.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.white
                        )
                    )
                }
                taskAdapter.differ.submitList(list3)
            } else {
                binding.chip3.setChipBackgroundColorResource(R.color.chipBackgroundColor)
                binding.chip3.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.textColor
                    )
                )
            }
        }
        binding.chip4.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.chip4.setChipBackgroundColorResource(R.color.buttonColor)
                if (!requireContext().isDarkThemeOn()) {
                    binding.chip4.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.white
                        )
                    )
                }
                taskAdapter.differ.submitList(list4)
            } else {
                binding.chip4.setChipBackgroundColorResource(R.color.chipBackgroundColor)
                binding.chip4.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.textColor
                    )
                )
            }
        }
        binding.chip5.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.chip5.setChipBackgroundColorResource(R.color.buttonColor)
                if (!requireContext().isDarkThemeOn()) {
                    binding.chip5.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.white
                        )
                    )
                }
                taskAdapter.differ.submitList(list5)
            } else {
                binding.chip5.setChipBackgroundColorResource(R.color.chipBackgroundColor)
                binding.chip5.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.textColor
                    )
                )
            }
        }
        binding.chip6.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.chip6.setChipBackgroundColorResource(R.color.buttonColor)
                if (!requireContext().isDarkThemeOn()) {
                    binding.chip6.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.white
                        )
                    )
                }
                taskAdapter.differ.submitList(list6)
            } else {
                binding.chip6.setChipBackgroundColorResource(R.color.chipBackgroundColor)
                binding.chip6.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.textColor
                    )
                )
            }
        }
        binding.chip7.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.chip7.setChipBackgroundColorResource(R.color.buttonColor)
                if (!requireContext().isDarkThemeOn()) {
                    binding.chip7.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.white
                        )
                    )
                }
                taskAdapter.differ.submitList(list7)
            } else {
                binding.chip7.setChipBackgroundColorResource(R.color.chipBackgroundColor)
                binding.chip7.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.textColor
                    )
                )
            }
        }
    }

    private fun addList1() {
        list1.addAll(list2)
        list1.addAll(list3)
        list1.addAll(list4)
        list1.addAll(list5)
    }

    private fun addList2() {
        list2.add(
            TaskModel(
                1,
                R.drawable.d1,
                getString(R.string.sending_emails),
                getString(R.string.do_effective_communication_with_colleagues)
            )
        )
        list2.add(
            TaskModel(
                2,
                R.drawable.et2,
                getString(R.string.write_letters),
                getString(R.string.write_formal_application_for_jobs)
            )
        )
        list2.add(
            TaskModel(
                3,
                R.drawable.d2,
                getString(R.string.job_interview),
                getString(R.string.prepare_for_your_job_interview)
            )
        )
        list2.add(
            TaskModel(
                4,
                R.drawable.d3,
                getString(R.string.proof_reading),
                getString(R.string.analyze_and_correct_mistakes_of_letters)
            )
        )
        list2.add(
            TaskModel(
                5,
                R.drawable.et5,
                getString(R.string.translation),
                getString(R.string.translate_any_text_or_phrases)
            )
        )
    }

    private fun addList3() {
        list3.add(
            TaskModel(
                6,
                R.drawable.et1,
                getString(R.string.write_assignments),
                getString(R.string.get_help_for_your_assignments)
            )
        )
        list3.add(
            TaskModel(
                7,
                R.drawable.et2,
                getString(R.string.exam_preparation),
                getString(R.string.prepare_for_your_exams)
            )
        )
        list3.add(
            TaskModel(
                8,
                R.drawable.ct3,
                getString(R.string.career_guidance),
                getString(R.string.get_advice_for_your_career)
            )
        )
        list3.add(
            TaskModel(
                9,
                R.drawable.et4,
                getString(R.string.study_tips),
                getString(R.string.tips_for_different_subjects)
            )
        )
        list3.add(
            TaskModel(
                10,
                R.drawable.et6,
                getString(R.string.recommendation),
                getString(R.string.recommending_educations_content)
            )
        )

    }

    private fun addList4() {
        list4.add(
            TaskModel(
                11,
                R.drawable.ot1,
                getString(R.string.engaging_captions),
                getString(R.string.write_captions_for_twitter)
            )
        )
        list4.add(
            TaskModel(
                12,
                R.drawable.ot2,
                getString(R.string.audience_engagement),
                getString(R.string.strategies_to_engage_audience)
            )
        )
        list4.add(
            TaskModel(
                13,
                R.drawable.ot3,
                getString(R.string.content_ideas),
                getString(R.string.ideas_for_visual_content)
            )
        )
        list4.add(
            TaskModel(
                14,
                R.drawable.ot4,
                getString(R.string.make_posts),
                getString(R.string.create_engaging_posts_for_social_media)
            )
        )
        list4.add(
            TaskModel(
                15,
                R.drawable.ot5,
                getString(R.string.hashtag_suggestion),
                getString(R.string.get_trending_hashtags_for_posts)
            )
        )
        list4.add(
            TaskModel(
                16,
                R.drawable.ot6,
                getString(R.string.video_scripts),
                getString(R.string.awesome_scripts_for_your_videos)
            )
        )

    }

    private fun addList5() {
        list5.add(
            TaskModel(
                17,
                R.drawable.d4,
                getString(R.string.stress_management),
                getString(R.string.get_tips_to_manage_stress)
            )
        )
        list5.add(
            TaskModel(
                18,
                R.drawable.d5,
                getString(R.string.weight_management),
                getString(R.string.strategies_for_effective_weight_management)
            )
        )
        list5.add(
            TaskModel(
                19,
                R.drawable.d6,
                getString(R.string.health_education),
                getString(R.string.get_help_on_a_health_topic)
            )
        )
        list5.add(
            TaskModel(
                20,
                R.drawable.d8,
                getString(R.string.workout_planning),
                getString(R.string.get_a_cool_physique)
            )
        )
        list5.add(
            TaskModel(
                21,
                R.drawable.d7,
                getString(R.string.exercise_recommendations),
                getString(R.string.make_yourself_fit_and_energetic)
            )
        )

    }

    private fun addList6() {
        list6.add(
            TaskModel(
                22,
                R.drawable.ct2,
                getString(R.string.pet_care),
                getString(R.string.get_advice_on_general_pet_care)
            )
        )
        list6.add(
            TaskModel(
                23,
                R.drawable.p3,
                getString(R.string.pet_psychology),
                getString(R.string.understand_your_pet_s_behavior_and_psychology)
            )
        )
        list6.add(
            TaskModel(
                24,
                R.drawable.p2,
                getString(R.string.pet_first_aid),
                getString(R.string.get_basic_guidance_on_administering_first_aid)
            )
        )


    }

    private fun addList7() {
        list7.add(
            TaskModel(
                25,
                R.drawable.r1,
                getString(R.string.recipe_suggestion),
                getString(R.string.get_a_wide_range_of_recipe_ideas)
            )
        )
        list7.add(
            TaskModel(
                26,
                R.drawable.r2,
                getString(R.string.ingredient_substitution),
                getString(R.string.get_suggestions_for_suitable_substitutions)
            )
        )
        list7.add(
            TaskModel(
                27,
                R.drawable.r3,
                getString(R.string.cooking_for_occasions),
                getString(R.string.get_recipe_ideas_menu_planning_assistance)
            )
        )


    }
//    private fun setUpAdapter() {
//        taskAdapter = TaskAdapter(this) {
//            TaskBottomSheet(requireActivity()).showTaskSheet(it.id, it.title) {
//                navigateToFragment(
//                    R.id.chatFragment,
//                    null,
//                    Bundle().apply { putString("homeToChat", it) })
//            }
//        }
//        binding.tasksRv.adapter = taskAdapter
//        taskAdapter.differ.submitList(list1)
//    }
//private fun setUpAdapter() {
//    Log.d("HomeFragment", "Setting up adapter")
//    taskAdapter = TaskAdapter(this) {
//        Log.d("HomeFragment", "Navigating to chatFragment with title: ${it.title}")
//        navigateToFragment(
//            R.id.chatFragment,
//            null,
//            Bundle().apply { putString("homeToChat", it.title) }
//        )
//    }
//    binding.tasksRv.adapter = taskAdapter
//    taskAdapter.differ.submitList(list1)
//    Log.d("HomeFragment", "Adapter set and list submitted")
//}
    private fun setUpAdapter() {
        Log.d("HomeFragment", "Setting up adapter")
        taskAdapter = TaskAdapter(this) {
            Log.d("HomeFragment", "Navigating to chatFragment with title: ${it.title}")
            navigateToFragment(
                R.id.chatFragment,
                null,
                Bundle().apply {
                    putString("homeToChat", it.title)
                    putString("title", it.title) // Pass the title
                }
            )
        }
        binding.tasksRv.adapter = taskAdapter
        taskAdapter.differ.submitList(list1)
        Log.d("HomeFragment", "Adapter set and list submitted")
    }

    private fun loadBanner(activity: Activity, nativeContainer: ConstraintLayout, adMobContainer: FrameLayout, adMobId: String) {
//        val bannerAdView = AdView(activity)
//        adMobContainer.removeAllViews()
//        adMobContainer.addView(bannerAdView)
//        bannerAdView.adUnitId = adMobId
////        val extras = Bundle()
////        extras.putString("collapsible", "bottom")
//        val adRequest: AdRequest = AdRequest.Builder().build()
//        val adSize = getAdSize(activity)
//        bannerAdView.setAdSize(adSize)
//        bannerAdView.loadAd(adRequest)
//        val loadingAD = nativeContainer.findViewById<TextView>(R.id.loading_ad_collapsable)
//        loadingAD.visibility = View.VISIBLE
//        bannerAdView.adListener = object : AdListener() {
//            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
//                super.onAdFailedToLoad(loadAdError)
                nativeContainer.visibility = View.GONE
//            }
//
//            override fun onAdLoaded() {
//                super.onAdLoaded()
//                loadingAD.visibility = View.GONE
//                nativeContainer.visibility = View.VISIBLE
//                adMobContainer.visibility = View.VISIBLE
//            }
//        }
    }

//    private fun getAdSize(activity: Activity): AdSize {
//        //Determine the screen width to use for the ad width.
//        val display: Display = activity.windowManager.defaultDisplay
//        val outMetrics = DisplayMetrics()
//        display.getMetrics(outMetrics)
//        val widthPixels = outMetrics.widthPixels.toFloat()
//        val density = outMetrics.density
//
//        //you can also pass your selected width here in dp
//        val adWidth = (widthPixels / density).toInt()
//
//        //return the optimal size depends on your orientation (landscape or portrait)
//        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth)
//    }


}