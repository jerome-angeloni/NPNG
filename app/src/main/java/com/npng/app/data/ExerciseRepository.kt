package com.npng.app.data

interface ExerciseRepository {
    suspend fun getAll(): List<Exercise>
}

/**
 * In-memory catalogue. Every exercise points at its bundled images in
 * `app/src/main/assets/workouts/`: a 192x192 WebP thumbnail for lists and a
 * full-size JPEG for the future session screen. Assets live in the same order as [Exercise.id].
 */
class InMemoryExerciseRepository : ExerciseRepository {

    override suspend fun getAll(): List<Exercise> = exercises

    private companion object {
        val exercises = listOf(
            Exercise(1, "Push-ups", "workouts/thumbnails/1-push-ups.webp", "workouts/full/1-push-ups.jpeg"),
            Exercise(2, "Sit-ups", "workouts/thumbnails/2-sit-ups.webp", "workouts/full/2-sit-ups.jpeg"),
            Exercise(3, "Pull-ups", "workouts/thumbnails/3-pull-ups.webp", "workouts/full/3-pull-ups.jpeg"),
            Exercise(4, "Squats", "workouts/thumbnails/4-squats.webp", "workouts/full/4-squats.jpeg"),
            Exercise(5, "Lunges", "workouts/thumbnails/5-lunges.webp", "workouts/full/5-lunges.jpeg"),
            Exercise(6, "Plank", "workouts/thumbnails/6-plank.webp", "workouts/full/6-plank.jpeg"),
            Exercise(7, "Burpees", "workouts/thumbnails/7-burpees.webp", "workouts/full/7-burpees.jpeg"),
            Exercise(8, "Jumping jacks", "workouts/thumbnails/8-jumping-jacks.webp", "workouts/full/8-jumping-jacks.jpeg"),
            Exercise(9, "Mountain climbers", "workouts/thumbnails/9-moutain-climbers.webp", "workouts/full/9-moutain-climbers.jpeg"),
            Exercise(10, "Dips", "workouts/thumbnails/10-dips.webp", "workouts/full/10-dips.jpeg"),
            Exercise(11, "Crunches", "workouts/thumbnails/11-crunches.webp", "workouts/full/11-crunches.jpeg"),
            Exercise(12, "Leg raises", "workouts/thumbnails/12-leg-raises2.webp", "workouts/full/12-leg-raises2.jpeg"),
            Exercise(13, "Glute bridges", "workouts/thumbnails/13-glute-bridges.webp", "workouts/full/13-glute-bridges.jpeg"),
            Exercise(14, "Calf raises", "workouts/thumbnails/14-calf-raises.webp", "workouts/full/14-calf-raises.jpeg"),
            Exercise(15, "Wall sit", "workouts/thumbnails/15-wall-sit.webp", "workouts/full/15-wall-sit.jpeg"),
            Exercise(16, "High knees", "workouts/thumbnails/16-high-knees.webp", "workouts/full/16-high-knees.jpeg"),
            Exercise(17, "Russian twists", "workouts/thumbnails/17-russian-twists.webp", "workouts/full/17-russian-twists.jpeg"),
            Exercise(18, "Diamond push-ups", "workouts/thumbnails/18-diamond-push-ups.webp", "workouts/full/18-diamond-push-ups.jpeg"),
            Exercise(19, "Superman", "workouts/thumbnails/19-superman.webp", "workouts/full/19-superman.jpeg"),
            Exercise(20, "Bicycle crunches", "workouts/thumbnails/20-bicycle-crunches.webp", "workouts/full/20-bicycle-crunches.jpeg"),
            Exercise(21, "Box jumps", "workouts/thumbnails/21-box-jumps.webp", "workouts/full/21-box-jumps.jpeg"),
            Exercise(22, "Jump rope", "workouts/thumbnails/22-jump-rope.webp", "workouts/full/22-jump-rope.jpeg"),
            Exercise(23, "Bear crawl", "workouts/thumbnails/23-bear-crawl.webp", "workouts/full/23-bear-crawl.jpeg"),
            Exercise(24, "Shadow boxing", "workouts/thumbnails/24-shadow-boxing.webp", "workouts/full/24-shadow-boxing.jpeg"),
            Exercise(25, "Side lunges", "workouts/thumbnails/25-side-lunges.webp", "workouts/full/25-side-lunges.jpeg"),
            Exercise(26, "Inchworm", "workouts/thumbnails/26-inchworm.webp", "workouts/full/26-inchworm.jpeg"),
            Exercise(27, "Frog jumps", "workouts/thumbnails/27-frog-jump.webp", "workouts/full/27-frog-jump.jpeg"),
            Exercise(28, "Spiderman push-ups", "workouts/thumbnails/28-spiderman-push-ups.webp", "workouts/full/28-spiderman-push-ups.jpeg"),
            Exercise(29, "Crab walk", "workouts/thumbnails/29-crab-walk.webp", "workouts/full/29-crab-walk.jpeg"),
            Exercise(30, "Squat jumps", "workouts/thumbnails/30-squat-jump.webp", "workouts/full/30-squat-jump.jpeg"),
        )
    }
}
