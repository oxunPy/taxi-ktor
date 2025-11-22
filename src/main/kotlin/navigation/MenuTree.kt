package com.example.navigation

import com.example.common.Commands
import com.example.common.Messages

object MenuTree {

    val passengerMenuItemNav =
        MenuNode("/start", Messages.welcomeToBot)
        .setNextMove(MenuNode(Commands.bookPlayerSeat, Messages.chooseHowManySeats))
        .setNextMove(MenuNode(Commands.inputRoute, Messages.chooseRouteForPassenger))
            .setNextMove(MenuNode(Commands.inputDepartureTime, Messages.chooseDepartureTime))
        .setNextMove(MenuNode(Commands.inputPhoneNumber, Messages.contactUs))
            .prevMenu?.prevMenu?.prevMenu?.prevMenu ?: MenuNode("/start", Messages.welcomeToBot)

    val shippingPackMenuItemNav =
        MenuNode("/start", Messages.welcomeToBot)
        .setNextMove(MenuNode(Commands.deliverItems, Messages.chooseRouteForDelivery))
            .setNextMove(MenuNode(Commands.inputDispatchTime, Messages.chooseDispatchTime))
        .setNextMove(MenuNode(Commands.inputPhoneNumber, Messages.contactUs))
            .prevMenu?.prevMenu?.prevMenu ?: MenuNode("/start", Messages.welcomeToBot)

    private fun findPositionNode(command: String, startNode: MenuNode?): MenuNode? {
        var temp: MenuNode? = startNode
        while(temp != null && temp.command != command) {
            temp = temp.nextMenu
        }

        return temp
    }

    fun nextPassengerMenu(command: String): MenuNode? {
        val node = findPositionNode(command, passengerMenuItemNav)
        return node?.nextMenu
    }

    fun nextShippingPackMenu(command: String): MenuNode? {
        val node = findPositionNode(command, shippingPackMenuItemNav)
        return node?.nextMenu
    }

    fun MenuNode?.maxStepsFurther(): Int {
        if(this == null) return 0
        return 1 + nextMenu.maxStepsFurther()
    }
}