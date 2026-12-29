package com.example.niaclone.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.google.common.truth.Truth.assertThat
import org.junit.Test

import org.junit.Assert.*
import org.junit.Before
import kotlin.test.assertFails
import kotlin.test.assertFailsWith

data object TestFirstTopLevelKey : NavKey
data object TestSecondTopLevelKey : NavKey
data object TestThirdTopLevelKey : NavKey
data object TestKeyFirst : NavKey
data object TestKeySecond : NavKey


class NavigatorTest {
    private lateinit var navigationState: NavigationState
    private lateinit var navigator: Navigator

    @Before
    fun setup() {
        val startKey = TestFirstTopLevelKey
        val topLevelStack = NavBackStack<NavKey>(startKey)
        val topLevelKeys = listOf<NavKey>(
            startKey,
            TestSecondTopLevelKey,
            TestThirdTopLevelKey
        )
        val subStack = topLevelKeys.associateWith { key ->
            NavBackStack(key)

        }
        navigationState = NavigationState(
            startKey = startKey,
            topLevelStack = topLevelStack,
            subStacks = subStack
        )
        navigator = Navigator((navigationState))
    }

    @Test
    fun testStartKey() {
        assertThat(navigationState.startKey).isEqualTo(TestFirstTopLevelKey)
        assertThat(navigationState.currentTopLevelKey).isEqualTo(TestFirstTopLevelKey)
    }

    @Test
    fun testNavigate() {
        navigator.navigate(TestKeyFirst)

        assertThat(navigationState.currentTopLevelKey).isEqualTo(TestFirstTopLevelKey)
        assertThat(navigationState.subStacks[TestFirstTopLevelKey]?.last()).isEqualTo(TestKeyFirst)
    }

    @Test
    fun testNavigateTopLevel() {
        navigator.navigate(TestSecondTopLevelKey)
        assertThat(navigationState.currentTopLevelKey).isEqualTo(TestSecondTopLevelKey)
    }

    @Test
    fun testNavigateSingleTop() {
        navigator.navigate(TestKeyFirst)

        assertThat(navigationState.currentSubStack).containsExactly(
            TestFirstTopLevelKey,
            TestKeyFirst
        ).inOrder()

        navigator.navigate(TestKeyFirst)

        assertThat(navigationState.currentSubStack).containsExactly(
            TestFirstTopLevelKey,
            TestKeyFirst
        ).inOrder()
    }


    @Test
    fun testSubStack() {
        navigator.navigate(TestKeyFirst)

        assertThat(navigationState.currentKey).isEqualTo(TestKeyFirst)
        assertThat(navigationState.currentTopLevelKey).isEqualTo(TestFirstTopLevelKey)

        navigator.navigate(TestKeySecond)

        assertThat(navigationState.currentKey).isEqualTo(TestKeySecond)
        assertThat(navigationState.currentTopLevelKey).isEqualTo(TestFirstTopLevelKey)
    }

    @Test
    fun testMultiStack() {

        navigator.navigate(TestKeyFirst)

        assertThat(navigationState.currentTopLevelKey).isEqualTo(TestFirstTopLevelKey)
        assertThat(navigationState.currentKey).isEqualTo(TestKeyFirst)

        navigator.navigate(TestSecondTopLevelKey)

        assertThat(navigationState.currentTopLevelKey).isEqualTo(TestSecondTopLevelKey)
        assertThat(navigationState.currentKey).isEqualTo(TestSecondTopLevelKey)

        navigator.navigate(TestFirstTopLevelKey)

        assertThat(navigationState.currentTopLevelKey).isEqualTo(TestFirstTopLevelKey)
        assertThat(navigationState.currentKey).isEqualTo(TestKeyFirst)

    }

    @Test
    fun testPopOneNonTopLevel() {
        navigator.navigate(TestKeyFirst)
        navigator.navigate(TestKeySecond)

        assertThat(navigationState.currentSubStack).containsExactly(
            TestFirstTopLevelKey, TestKeyFirst, TestKeySecond
        ).inOrder()

        navigator.goBack()

        assertThat(navigationState.currentSubStack).containsExactly(
            TestFirstTopLevelKey, TestKeyFirst
        ).inOrder()

        assertThat(navigationState.currentKey).isEqualTo(TestKeyFirst)
        assertThat(navigationState.currentTopLevelKey).isEqualTo(TestFirstTopLevelKey)
    }

    @Test
    fun testPopOneTopLevel() {

        navigator.navigate(TestKeyFirst)
        navigator.navigate(TestSecondTopLevelKey)

        assertThat(navigationState.currentSubStack).containsExactly(TestSecondTopLevelKey).inOrder()

        navigator.goBack()

        assertThat(navigationState.currentSubStack).containsExactly(
            TestFirstTopLevelKey,
            TestKeyFirst
        ).inOrder()
    }

    @Test
    fun popMultipleNonTopLevel() {

    }

    @Test
    fun popMultipleTopLevel() {

        navigator.navigate(TestSecondTopLevelKey)
        navigator.navigate(TestKeyFirst)

        navigator.navigate(TestThirdTopLevelKey)
        navigator.navigate(TestKeySecond)

        repeat(4) {
            navigator.goBack()
        }

        assertThat(navigationState.currentSubStack).containsExactly(
            TestFirstTopLevelKey
        ).inOrder()
    }


    @Test
    fun throwOnEmptyBackStack() {
        assertFailsWith<IllegalStateException> {
            navigator.goBack()
        }
    }

    @Test
    fun throwOnBackFromStartTopLevelWithDeepLinkKey() {
        navigationState.subStacks.getValue(TestFirstTopLevelKey)[0] = TestKeyFirst
        assertThat(navigationState.isAtTopLevel).isTrue()

        assertFailsWith<IllegalStateException> {
            navigator.goBack()
        }
    }

    @Test
    fun popTopLevelWhenRootKeyDiffersFromTopLevelKey() {
    }

}