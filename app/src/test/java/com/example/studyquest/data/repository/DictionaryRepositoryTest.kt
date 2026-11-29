
package com.example.studyquest.data.repository

import com.example.studyquest.data.remote.DictionaryApi
import com.example.studyquest.data.remote.DictionaryDefinitionDto
import com.example.studyquest.data.remote.DictionaryEntryDto
import com.example.studyquest.data.remote.DictionaryMeaningDto
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class DictionaryRepositoryTest {

    private fun sampleEntry(
        definition: String = "To examine carefully.",
        example: String? = "Analyse the results."
    ): DictionaryEntryDto {
        return DictionaryEntryDto(
            word = "analyse",
            meanings = listOf(
                DictionaryMeaningDto(
                    partOfSpeech = "verb",
                    definitions = listOf(
                        DictionaryDefinitionDto(
                            definition = definition,
                            example = example
                        )
                    )
                )
            )
        )
    }

    private class FakeDictionaryApi(
        private val entries: List<DictionaryEntryDto> = emptyList(),
        private val exception: Exception? = null
    ) : DictionaryApi {

        override suspend fun getWord(
            word: String
        ): List<DictionaryEntryDto> {
            exception?.let { throw it }
            return entries
        }
    }

    @Test
    fun validResponseReturnsWordInsight() = runBlocking {
        val repository = DictionaryRepository(
            FakeDictionaryApi(entries = listOf(sampleEntry()))
        )

        val result = repository.getWordInsight("analyse")

        assertTrue(result.isSuccess)
        assertEquals("analyse", result.getOrNull()?.word)
        assertEquals("verb", result.getOrNull()?.partOfSpeech)
        assertEquals(
            "To examine carefully.",
            result.getOrNull()?.definition
        )
    }

    @Test
    fun missingExampleIsAllowed() = runBlocking {
        val repository = DictionaryRepository(
            FakeDictionaryApi(
                entries = listOf(sampleEntry(example = null))
            )
        )

        val result = repository.getWordInsight("analyse")

        assertTrue(result.isSuccess)
        assertNull(result.getOrNull()?.example)
    }

    @Test
    fun emptyResponseReturnsFailure() = runBlocking {
        val repository = DictionaryRepository(
            FakeDictionaryApi()
        )

        val result = repository.getWordInsight("unknown")

        assertTrue(result.isFailure)
    }

    @Test
    fun emptyDefinitionReturnsFailure() = runBlocking {
        val repository = DictionaryRepository(
            FakeDictionaryApi(
                entries = listOf(sampleEntry(definition = ""))
            )
        )

        val result = repository.getWordInsight("analyse")

        assertTrue(result.isFailure)
    }

    @Test
    fun networkFailureReturnsFailure() = runBlocking {
        val repository = DictionaryRepository(
            FakeDictionaryApi(
                exception = IOException("No internet connection")
            )
        )

        val result = repository.getWordInsight("analyse")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
    }
}
