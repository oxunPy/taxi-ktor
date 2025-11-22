package com.example.navigation

class MenuNode(
    var command: String,
    var message: String,
    var prevMenu: MenuNode? = null,
    var nextMenu: MenuNode? = null
) {
    fun setNextMove(nextNode: MenuNode): MenuNode {
        nextNode.prevMenu = this
        this.nextMenu = nextNode
        return nextNode
    }
}