package com.npng.app.data

interface ExerciseRepository {
    suspend fun getAll(): List<Exercise>
}

class InMemoryExerciseRepository : ExerciseRepository {

    override suspend fun getAll(): List<Exercise> = exercises

    private companion object {
        val exercises = listOf(
            "Push-ups",
            "Sit-ups",
            "Pull-ups",
            "Squats",
            "Lunges",
            "Plank",
            "Burpees",
            "Jumping jacks",
            "Mountain climbers",
            "Dips",
            "Crunches",
            "Leg raises",
            "Glute bridges",
            "Calf raises",
            "Wall sit",
            "High knees",
            "Russian twists",
            "Diamond push-ups",
            "Superman",
            "Bicycle crunches",
            "Box jumps",
            "Jump rope",
            "Bear crawl",
            "Shadow boxing",
            "Side lunges",
            "Inchworm",
            "Frog jumps",
            "Spiderman push-ups",
            "Crab walk",
            "Squat jumps",
        ).mapIndexed { index, name -> Exercise(id = index + 1, name = name) }
    }
}
