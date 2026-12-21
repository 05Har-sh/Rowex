package com.example.rowex.domain.model

enum class TrackingType(val displayName: String) {
    WEIGHT_REPS("Weight & Reps"),
    WEIGHT_REPS_EACH("Weight & Reps (Each Side)"),
    BW_REPS("Bodyweight Reps"),
    ASSISTED_BW_REPS("Assisted Bodyweight Reps"),
    DURATION("Duration"),
    WEIGHTED_DISTANCE("Weighted Distance"),
    CARDIO_RUN("Cardio Run"),
    CARDIO_CYCLE("Cardio Cycle"),
    CARDIO_SWIM("Cardio Swim"),
    CARDIO_ROW("Cardio Row"),
    CARDIO_STAIRS("Cardio Stairs"),
    CARDIO_HIIT("Cardio HIIT")
}
