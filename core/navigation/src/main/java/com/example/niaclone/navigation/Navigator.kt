package com.example.niaclone.navigation

import androidx.compose.runtime.key
import androidx.navigation3.runtime.NavKey

class Navigator(val state: NavigationState) {

    fun navigate(key: NavKey){
        when(key){
            state.currentTopLevelKey -> clearSubStack()
            in state.topLevelKeys ->goToTopLevel(key)
            else -> goToKey(key)
        }
    }

    // Go back to previous navigation key
    fun goBack(){
        when {
            !state.isAtTopLevel -> state.currentSubStack.removeLastOrNull()
            state.currentTopLevelKey == state.startKey ->
                error("you can not go back from the start route")
            else -> state.topLevelStack.removeLastOrNull()
        }
    }

    private fun goToKey(navKey: NavKey){
        state.currentSubStack.apply {
            // remove it if it is already in the stack so it is added at the end
            remove(navKey)
            add(navKey)
        }
    }

    private fun goToTopLevel(navKey: NavKey){
        state.topLevelStack.apply {
            if ( navKey == state.startKey) {
                // it is the start key. Clear the stack so it is added as the only key
                clear()
            } else {
                // Remove it if it's already in the stack so it's added at the end
                remove(navKey)
            }
            add(navKey)
        }
    }

    // Clearing all but the root key in the current sub stack.
    private fun clearSubStack(){
        state.currentSubStack.run {
            if (size > 1) subList(1,size).clear()
        }
    }
}