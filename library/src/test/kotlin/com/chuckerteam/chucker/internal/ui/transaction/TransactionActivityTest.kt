package com.chuckerteam.chucker.internal.ui.transaction

import androidx.lifecycle.MutableLiveData
import androidx.viewpager.widget.ViewPager
import com.chuckerteam.chucker.R
import com.chuckerteam.chucker.internal.data.entity.HttpTransaction
import com.chuckerteam.chucker.internal.data.repository.HttpTransactionRepository
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.runs
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class TransactionActivityTest {
    @Test
    fun `clearing an open transaction closes details with all three tabs observing`() {
        val transaction = MutableLiveData<HttpTransaction?>(HttpTransaction())
        val repository = mockk<HttpTransactionRepository>()
        every { repository.getTransaction(any()) } returns transaction

        mockkObject(RepositoryProvider) {
            every { RepositoryProvider.initialize(any()) } just runs
            every { RepositoryProvider.transaction() } returns repository
            Robolectric.buildActivity(TransactionActivity::class.java).setup().use { controller ->
                val activity = controller.get()
                // 同时激活概览、请求和响应页，确保清理记录时三个观察者都会收到通知。
                val pager = requireNotNull(activity.findViewById<ViewPager>(R.id.viewPager))
                pager.offscreenPageLimit = 2
                val fragments = activity.supportFragmentManager.fragments
                assertThat(fragments.filterIsInstance<TransactionOverviewFragment>()).hasSize(1)
                assertThat(fragments.filterIsInstance<TransactionPayloadFragment>()).hasSize(2)
                assertThat(activity.isFinishing).isFalse()

                // 请求和响应正文可以为空。只有整条记录消失时才应关闭详情页。
                transaction.value = null
                assertThat(activity.isFinishing).isTrue()
            }
        }
    }
}
