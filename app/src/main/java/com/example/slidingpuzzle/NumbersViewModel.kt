package com.example.slidingpuzzle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlin.random.Random

// Represents the direction of a user's slide gesture.
enum class MoveDirection {
    UP, DOWN, LEFT, RIGHT
}

class NumbersViewModel : ViewModel() {
    private val gridSize = 3

    // tiles: flat list of 9 ints 1..8 and 0 for empty
    var tiles by mutableStateOf(generateSolvableTiles())
        private set

    var moves by mutableStateOf(0)
        private set

    var isSolved by mutableStateOf(false)
        private set

    // New puzzle
    fun newPuzzle() {
        tiles = generateSolvableTiles()
        moves = 0
        isSolved = false
    }

    /**
     * Attempts to move a tile at a given index in a specific direction.
     * The move is only valid if the target space is the empty tile (0).
     *
     * @param index The index of the tile to move.
     * @param direction The direction of the slide.
     * @return True if the move was successful, false otherwise.
     */
    fun moveTile(index: Int, direction: MoveDirection): Boolean {
        if (isSolved) return false

        val emptyIndex = tiles.indexOf(0)

        val row = index / gridSize
        val col = index % gridSize

        // Calculate the index of the tile's destination based on the swipe direction
        val targetIndex = when (direction) {
            MoveDirection.UP -> if (row > 0) index - gridSize else -1
            MoveDirection.DOWN -> if (row < gridSize - 1) index + gridSize else -1
            MoveDirection.LEFT -> if (col > 0) index - 1 else -1
            MoveDirection.RIGHT -> if (col < gridSize - 1) index + 1 else -1
        }

        // The move is valid only if the destination is the empty tile
        if (targetIndex == emptyIndex) {
            val newTiles = tiles.toMutableList()
            newTiles[emptyIndex] = tiles[index]
            newTiles[index] = 0
            tiles = newTiles
            moves++
            isSolved = checkSolved()
            return true
        }
        return false
    }

    private fun checkSolved(): Boolean {
        return tiles == solvedState
    }

    companion object {
        private val random = Random(System.nanoTime())
        private val solvedState = listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

        private fun generateSolvableTiles(): List<Int> {
            val base = mutableListOf(1, 2, 3, 4, 5, 6, 7, 8, 0)
            do {
                base.shuffle(random)
            } while (!isSolvable(base) || base == solvedState)
            return base.toList()
        }

        // For 3x3: number of inversions must be even
        private fun isSolvable(arr: List<Int>): Boolean {
            val flat = arr.filter { it != 0 }
            var inversions = 0
            for (i in flat.indices) {
                for (j in i + 1 until flat.size) {
                    if (flat[i] > flat[j]) inversions++
                }
            }
            return inversions % 2 == 0
        }
    }
}
