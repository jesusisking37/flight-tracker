package com.daniel.flighttracker.data

/**
 * Splits the flight card's elements into display blocks: neighbouring stat tiles
 * (altitude, speed, heading, vertical speed) share one row, everything else stands alone.
 */
fun List<CardElement>.groupedForCard(): List<List<CardElement>> {
    val blocks = mutableListOf<MutableList<CardElement>>()
    for (element in this) {
        val last = blocks.lastOrNull()
        if (element.isStat && last != null && last.first().isStat) {
            last.add(element)
        } else {
            blocks.add(mutableListOf(element))
        }
    }
    return blocks
}
