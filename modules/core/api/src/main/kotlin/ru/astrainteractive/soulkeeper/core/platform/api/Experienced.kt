package ru.astrainteractive.soulkeeper.core.platform.api

interface Experienced {
    fun giveExperience(experience: Int)

    fun interface Resolver<T> {
        fun resolve(owner: T): Experienced
    }
}
