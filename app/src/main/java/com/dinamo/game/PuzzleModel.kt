package com.dinamo.game

import kotlin.random.Random

// MARK: - Direction Bitmasks
object Direction {
    const val NONE: Int = 0
    const val NORTH: Int = 1 shl 0 // 1 (0001)
    const val EAST: Int  = 1 shl 1 // 2 (0010)
    const val SOUTH: Int = 1 shl 2 // 4 (0100)
    const val WEST: Int  = 1 shl 3 // 8 (1000)

    val ALL = intArrayOf(NORTH, EAST, SOUTH, WEST)

    fun opposite(dir: Int): Int {
        return when (dir) {
            NORTH -> SOUTH
            EAST  -> WEST
            SOUTH -> NORTH
            WEST  -> EAST
            else  -> NONE
        }
    }

    fun delta(dir: Int): Pair<Int, Int> {
        return when (dir) {
            NORTH -> Pair(-1, 0)
            EAST  -> Pair(0, 1)
            SOUTH -> Pair(1, 0)
            WEST  -> Pair(0, -1)
            else  -> Pair(0, 0)
        }
    }

    fun rotateCW(mask: Int): Int {
        return ((mask shl 1) and 0x0F) or ((mask shr 3) and 0x01)
    }

    fun rotateCCW(mask: Int): Int {
        return ((mask shr 1) and 0x07) or ((mask shl 3) and 0x08)
    }
}

enum class PipeType {
    STRAIGHT,
    CORNER,
    T_JUNCTION,
    CROSS,
    SOURCE,
    SINK,
    BLOCK
}

class PuzzleCell(
    val row: Int,
    val col: Int,
    var type: PipeType,
    var baseMask: Int,
    var mask: Int = baseMask,
    var rotationSteps: Int = 0,
    var isSource: Boolean = false,
    var isSink: Boolean = false,
    var isLocked: Boolean = false,
    var isPowered: Boolean = false,
    var flowDistance: Int = -1,
    var currentAngle: Float = 0f,
    var targetAngle: Float = 0f
)

data class LevelCellDef(
    val row: Int,
    val col: Int,
    val type: PipeType,
    val mask: Int,
    val isSource: Boolean = false,
    val isSink: Boolean = false,
    val isLocked: Boolean = false
)

data class PuzzleLevel(
    val id: String,
    val name: String,
    val subtitle: String,
    val rows: Int,
    val cols: Int,
    val parMoves: Int,
    val cells: List<LevelCellDef>
)

object PuzzleLevels {
    val all: List<PuzzleLevel> = listOf(
        // Level 1: 4x4
        PuzzleLevel(
            id = "level-1",
            name = "STATION STARTUP",
            subtitle = "Route steam from boiler to turbine",
            rows = 4,
            cols = 4,
            parMoves = 6,
            cells = listOf(
                LevelCellDef(0, 0, PipeType.SOURCE, Direction.EAST, isSource = true),
                LevelCellDef(0, 1, PipeType.CORNER, Direction.WEST or Direction.SOUTH),
                LevelCellDef(0, 2, PipeType.CORNER, Direction.SOUTH or Direction.EAST),
                LevelCellDef(0, 3, PipeType.CORNER, Direction.WEST or Direction.SOUTH),

                LevelCellDef(1, 0, PipeType.CORNER, Direction.NORTH or Direction.EAST),
                LevelCellDef(1, 1, PipeType.CORNER, Direction.NORTH or Direction.EAST),
                LevelCellDef(1, 2, PipeType.STRAIGHT, Direction.NORTH or Direction.SOUTH),
                LevelCellDef(1, 3, PipeType.STRAIGHT, Direction.NORTH or Direction.SOUTH),

                LevelCellDef(2, 0, PipeType.STRAIGHT, Direction.NORTH or Direction.SOUTH),
                LevelCellDef(2, 1, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(2, 2, PipeType.CORNER, Direction.NORTH or Direction.EAST),
                LevelCellDef(2, 3, PipeType.CORNER, Direction.NORTH or Direction.WEST),

                LevelCellDef(3, 0, PipeType.CORNER, Direction.NORTH or Direction.EAST),
                LevelCellDef(3, 1, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(3, 2, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(3, 3, PipeType.SINK, Direction.WEST, isSink = true)
            )
        ),
        // Level 2: 4x5
        PuzzleLevel(
            id = "level-2",
            name = "T-MANIFOLD",
            subtitle = "Balance pressure through splitters",
            rows = 4,
            cols = 5,
            parMoves = 9,
            cells = listOf(
                LevelCellDef(0, 0, PipeType.SOURCE, Direction.SOUTH, isSource = true),
                LevelCellDef(0, 1, PipeType.CORNER, Direction.SOUTH or Direction.EAST),
                LevelCellDef(0, 2, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(0, 3, PipeType.CORNER, Direction.SOUTH or Direction.WEST),
                LevelCellDef(0, 4, PipeType.BLOCK, Direction.NONE),

                LevelCellDef(1, 0, PipeType.CORNER, Direction.NORTH or Direction.EAST),
                LevelCellDef(1, 1, PipeType.T_JUNCTION, Direction.WEST or Direction.EAST or Direction.SOUTH),
                LevelCellDef(1, 2, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(1, 3, PipeType.T_JUNCTION, Direction.WEST or Direction.NORTH or Direction.SOUTH),
                LevelCellDef(1, 4, PipeType.CORNER, Direction.SOUTH or Direction.WEST),

                LevelCellDef(2, 0, PipeType.BLOCK, Direction.NONE),
                LevelCellDef(2, 1, PipeType.STRAIGHT, Direction.NORTH or Direction.SOUTH),
                LevelCellDef(2, 2, PipeType.CORNER, Direction.EAST or Direction.SOUTH),
                LevelCellDef(2, 3, PipeType.CORNER, Direction.NORTH or Direction.WEST),
                LevelCellDef(2, 4, PipeType.STRAIGHT, Direction.NORTH or Direction.SOUTH),

                LevelCellDef(3, 0, PipeType.BLOCK, Direction.NONE),
                LevelCellDef(3, 1, PipeType.CORNER, Direction.NORTH or Direction.EAST),
                LevelCellDef(3, 2, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(3, 3, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(3, 4, PipeType.SINK, Direction.NORTH or Direction.WEST, isSink = true)
            )
        ),
        // Level 3: 5x5
        PuzzleLevel(
            id = "level-3",
            name = "CONDENSER LOOP",
            subtitle = "Cross conduits and secondary circuits",
            rows = 5,
            cols = 5,
            parMoves = 12,
            cells = listOf(
                LevelCellDef(0, 0, PipeType.SOURCE, Direction.EAST, isSource = true),
                LevelCellDef(0, 1, PipeType.CROSS, 15),
                LevelCellDef(0, 2, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(0, 3, PipeType.CORNER, Direction.SOUTH or Direction.WEST),
                LevelCellDef(0, 4, PipeType.CORNER, Direction.SOUTH or Direction.WEST),

                LevelCellDef(1, 0, PipeType.CORNER, Direction.SOUTH or Direction.EAST),
                LevelCellDef(1, 1, PipeType.STRAIGHT, Direction.NORTH or Direction.SOUTH),
                LevelCellDef(1, 2, PipeType.CORNER, Direction.NORTH or Direction.EAST),
                LevelCellDef(1, 3, PipeType.CROSS, 15),
                LevelCellDef(1, 4, PipeType.STRAIGHT, Direction.NORTH or Direction.SOUTH),

                LevelCellDef(2, 0, PipeType.STRAIGHT, Direction.NORTH or Direction.SOUTH),
                LevelCellDef(2, 1, PipeType.T_JUNCTION, Direction.NORTH or Direction.EAST or Direction.SOUTH),
                LevelCellDef(2, 2, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(2, 3, PipeType.STRAIGHT, Direction.NORTH or Direction.SOUTH),
                LevelCellDef(2, 4, PipeType.CORNER, Direction.NORTH or Direction.WEST),

                LevelCellDef(3, 0, PipeType.CORNER, Direction.NORTH or Direction.EAST),
                LevelCellDef(3, 1, PipeType.CORNER, Direction.NORTH or Direction.EAST),
                LevelCellDef(3, 2, PipeType.CROSS, 15),
                LevelCellDef(3, 3, PipeType.T_JUNCTION, Direction.NORTH or Direction.EAST or Direction.SOUTH),
                LevelCellDef(3, 4, PipeType.CORNER, Direction.SOUTH or Direction.WEST),

                LevelCellDef(4, 0, PipeType.BLOCK, Direction.NONE),
                LevelCellDef(4, 1, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(4, 2, PipeType.CORNER, Direction.NORTH or Direction.EAST),
                LevelCellDef(4, 3, PipeType.STRAIGHT, Direction.EAST or Direction.WEST),
                LevelCellDef(4, 4, PipeType.SINK, Direction.WEST or Direction.NORTH, isSink = true)
            )
        )
    )
}

class PuzzleGridEngine {
    var rows: Int = 0
    var cols: Int = 0
    var cells: Array<Array<PuzzleCell>> = emptyArray()
    var sourcePos: Pair<Int, Int> = Pair(0, 0)
    var sinkPos: Pair<Int, Int> = Pair(0, 0)
    var moveCount: Int = 0
    var parMoves: Int = 10
    var isSolved: Boolean = false
    var levelName: String = ""

    private val initialStates = mutableListOf<Triple<Int, Int, Int>>()

    fun loadLevel(level: PuzzleLevel, autoShuffle: Boolean = true) {
        levelName = level.name
        rows = level.rows
        cols = level.cols
        parMoves = level.parMoves
        moveCount = 0
        isSolved = false

        cells = Array(rows) { r ->
            Array(cols) { c ->
                PuzzleCell(r, c, PipeType.BLOCK, Direction.NONE)
            }
        }

        for (def in level.cells) {
            if (def.row in 0 until rows && def.col in 0 until cols) {
                val cell = cells[def.row][def.col]
                cell.type = def.type
                cell.baseMask = def.mask
                cell.mask = def.mask
                cell.isSource = def.isSource
                cell.isSink = def.isSink
                cell.isLocked = def.isLocked || def.isSource || def.isSink

                val angle = getBaseAngle(cell.type, cell.mask)
                cell.currentAngle = angle
                cell.targetAngle = angle

                if (cell.isSource) sourcePos = Pair(def.row, def.col)
                if (cell.isSink) sinkPos = Pair(def.row, def.col)
            }
        }

        if (autoShuffle) {
            shuffle()
        }

        initialStates.clear()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cell = cells[r][c]
                initialStates.add(Triple(r, c, cell.mask))
            }
        }

        updateFlow()
    }

    fun rotateCell(row: Int, col: Int, clockwise: Boolean = true): Boolean {
        if (row !in 0 until rows || col !in 0 until cols) return false
        val cell = cells[row][col]
        if (cell.isLocked || cell.type == PipeType.BLOCK || cell.mask == Direction.NONE) return false

        if (clockwise) {
            cell.mask = Direction.rotateCW(cell.mask)
            cell.targetAngle += 90f
            cell.rotationSteps = (cell.rotationSteps + 1) % 4
        } else {
            cell.mask = Direction.rotateCCW(cell.mask)
            cell.targetAngle -= 90f
            cell.rotationSteps = (cell.rotationSteps + 3) % 4
        }

        moveCount++
        updateFlow()
        return true
    }

    fun shuffle() {
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cell = cells[r][c]
                if (!cell.isLocked && cell.type != PipeType.BLOCK && cell.mask != Direction.NONE) {
                    if (cell.type == PipeType.CROSS && cell.mask == 15) continue
                    val turns = Random.nextInt(1, 4)
                    for (i in 0 until turns) {
                        cell.mask = Direction.rotateCW(cell.mask)
                    }
                    cell.rotationSteps = turns % 4
                    val angle = getBaseAngle(cell.type, cell.mask)
                    cell.currentAngle = angle
                    cell.targetAngle = angle
                }
            }
        }
        moveCount = 0
        updateFlow()
        if (isSolved) shuffle()
    }

    fun reset() {
        for ((r, c, mask) in initialStates) {
            val cell = cells[r][c]
            cell.mask = mask
            val angle = getBaseAngle(cell.type, cell.mask)
            cell.currentAngle = angle
            cell.targetAngle = angle
        }
        moveCount = 0
        updateFlow()
    }

    fun updateFlow(): Triple<Boolean, Int, Int> {
        var totalPipes = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cell = cells[r][c]
                cell.isPowered = false
                cell.flowDistance = -1
                if (cell.type != PipeType.BLOCK && cell.mask != Direction.NONE) {
                    totalPipes++
                }
            }
        }

        val sourceCell = cells.getOrNull(sourcePos.first)?.getOrNull(sourcePos.second)
        if (sourceCell == null || !sourceCell.isSource) return Triple(false, 0, 0)

        val queue = ArrayDeque<Pair<Int, Int>>()
        val visited = mutableSetOf<String>()

        sourceCell.isPowered = true
        sourceCell.flowDistance = 0
        visited.add("${sourcePos.first},${sourcePos.second}")
        queue.add(sourcePos)

        var sinkReached = false

        while (queue.isNotEmpty()) {
            val (cr, cc) = queue.removeFirst()
            val currCell = cells[cr][cc]

            for (dir in Direction.ALL) {
                if ((currCell.mask and dir) != 0) {
                    val (dr, dc) = Direction.delta(dir)
                    val nr = cr + dr
                    val nc = cc + dc

                    if (nr in 0 until rows && nc in 0 until cols) {
                        val neighbor = cells[nr][nc]
                        val opp = Direction.opposite(dir)

                        if ((neighbor.mask and opp) != 0) {
                            val key = "$nr,$nc"
                            if (!visited.contains(key)) {
                                visited.add(key)
                                neighbor.isPowered = true
                                neighbor.flowDistance = currCell.flowDistance + 1
                                if (neighbor.isSink) sinkReached = true
                                queue.add(Pair(nr, nc))
                            }
                        }
                    }
                }
            }
        }

        isSolved = sinkReached
        val count = visited.size
        val percent = if (totalPipes > 0) (count * 100) / totalPipes else 0
        return Triple(isSolved, count, percent)
    }

    fun getBaseAngle(type: PipeType, mask: Int): Float {
        return when (type) {
            PipeType.STRAIGHT -> if ((mask and Direction.EAST) != 0) 90f else 0f
            PipeType.CORNER -> when (mask) {
                Direction.NORTH or Direction.EAST -> 0f
                Direction.EAST or Direction.SOUTH -> 90f
                Direction.SOUTH or Direction.WEST -> 180f
                Direction.WEST or Direction.NORTH -> 270f
                else -> 0f
            }
            PipeType.T_JUNCTION -> when (mask) {
                Direction.NORTH or Direction.EAST or Direction.SOUTH -> 0f
                Direction.EAST or Direction.SOUTH or Direction.WEST -> 90f
                Direction.SOUTH or Direction.WEST or Direction.NORTH -> 180f
                Direction.WEST or Direction.NORTH or Direction.EAST -> 270f
                else -> 0f
            }
            PipeType.SOURCE -> when {
                (mask and Direction.EAST) != 0 -> 0f
                (mask and Direction.SOUTH) != 0 -> 90f
                (mask and Direction.WEST) != 0 -> 180f
                (mask and Direction.NORTH) != 0 -> 270f
                else -> 0f
            }
            PipeType.SINK -> when {
                (mask and Direction.WEST) != 0 -> 0f
                (mask and Direction.NORTH) != 0 -> 90f
                (mask and Direction.EAST) != 0 -> 180f
                (mask and Direction.SOUTH) != 0 -> 270f
                else -> 0f
            }
            else -> 0f
        }
    }
}
