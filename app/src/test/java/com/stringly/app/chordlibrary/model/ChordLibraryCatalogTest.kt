package com.stringly.app.chordlibrary.model

import org.junit.Assert.*
import org.junit.Test

class ChordLibraryCatalogTest {

    @Test
    fun testExactly84ChordDefinitions() {
        assertEquals(84, ChordLibraryCatalog.ENTRIES.size)
    }

    @Test
    fun testExactly12UniqueRoots() {
        val uniqueRoots = ChordLibraryCatalog.ENTRIES.map { it.root }.distinct()
        assertEquals(12, uniqueRoots.size)

        val expectedRoots = listOf("A", "Bb", "B", "C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab")
        assertEquals(expectedRoots.sorted(), uniqueRoots.sorted())
    }

    @Test
    fun testSevenChordQualitiesForEveryRoot() {
        val expectedQualities = setOf("MAJOR", "MINOR", "DOMINANT_7", "MAJOR_7", "ADD9", "SUS2", "SUS4")

        val entriesByRoot = ChordLibraryCatalog.ENTRIES.groupBy { it.root }
        assertEquals(12, entriesByRoot.size)

        for ((root, entries) in entriesByRoot) {
            assertEquals("Root $root should have exactly 7 entries", 7, entries.size)
            val qualities = entries.map { it.qualityId }.toSet()
            assertEquals("Root $root should have all 7 qualities", expectedQualities, qualities)
        }
    }

    @Test
    fun testExactExpectedIntervalSemitonesForEveryQuality() {
        val expectedIntervals = mapOf(
            "MAJOR" to listOf(0, 4, 7),
            "MINOR" to listOf(0, 3, 7),
            "DOMINANT_7" to listOf(0, 4, 7, 10),
            "MAJOR_7" to listOf(0, 4, 7, 11),
            "ADD9" to listOf(0, 4, 7, 14),
            "SUS2" to listOf(0, 2, 7),
            "SUS4" to listOf(0, 5, 7)
        )

        for (entry in ChordLibraryCatalog.ENTRIES) {
            val expected = expectedIntervals[entry.qualityId]
            assertNotNull("Quality ${entry.qualityId} must have an expected interval definition", expected)
            assertEquals(
                "Entry ${entry.id} (${entry.qualityId}) intervalSemitones must match master spec",
                expected,
                entry.intervalSemitones
            )
        }
    }

    @Test
    fun testChordTonePitchClassesMatchRootAndIntervals() {
        for (entry in ChordLibraryCatalog.ENTRIES) {
            val calculatedPitchClasses = entry.intervalSemitones
                .map { (entry.rootPitchClass + it) % 12 }
                .distinct()
                .sorted()

            val entryPitchClasses = entry.chordTonePitchClasses.distinct().sorted()

            assertEquals(
                "Entry ${entry.id} chordTonePitchClasses must equal pitch classes calculated from rootPitchClass (${entry.rootPitchClass}) and intervalSemitones (${entry.intervalSemitones})",
                calculatedPitchClasses,
                entryPitchClasses
            )
        }
    }

    @Test
    fun testDefaultVoicingIdExistsForEveryEntry() {
        for (entry in ChordLibraryCatalog.ENTRIES) {
            assertTrue(
                "Entry ${entry.id} defaultVoicingId (${entry.defaultVoicingId}) must exist in entry.voicings",
                entry.voicings.any { it.id == entry.defaultVoicingId }
            )
        }
    }

    @Test
    fun testAllChordIdsAndVoicingIdsAreUnique() {
        val chordIds = ChordLibraryCatalog.ENTRIES.map { it.id }
        assertEquals("All chord IDs in catalog must be unique", chordIds.size, chordIds.distinct().size)

        val voicingIds = ChordLibraryCatalog.ENTRIES.flatMap { entry -> entry.voicings.map { it.id } }
        assertEquals("All voicing IDs in catalog must be unique", voicingIds.size, voicingIds.distinct().size)
    }

    @Test
    fun testVoicingsCountDisplayOrderAndShapeCounterLabel() {
        for (entry in ChordLibraryCatalog.ENTRIES) {
            val count = entry.voicings.size
            assertTrue("Entry ${entry.id} must have 2 or 3 voicings, found $count", count in 2..3)

            for ((index, voicing) in entry.voicings.withIndex()) {
                val expectedOrder = index + 1
                assertEquals(
                    "Voicing ${voicing.id} displayOrder must be $expectedOrder",
                    expectedOrder,
                    voicing.displayOrder
                )

                val expectedShapeLabel = "Bentuk $expectedOrder dari $count"
                assertEquals(
                    "Voicing ${voicing.id} shapeCounterLabel must match $expectedShapeLabel",
                    expectedShapeLabel,
                    voicing.shapeCounterLabel
                )
            }
        }
    }

    @Test
    fun testVoicingsFretAndFingerDimensionsAndRanges() {
        for (entry in ChordLibraryCatalog.ENTRIES) {
            assertTrue("Entry ${entry.id} should have at least 2 voicings", entry.voicings.size >= 2)

            for (voicing in entry.voicings) {
                assertEquals("Voicing ${voicing.id} frets size must be 6", 6, voicing.frets.size)
                assertEquals("Voicing ${voicing.id} fingerNumbers size must be 6", 6, voicing.fingerNumbers.size)

                for (i in 0 until 6) {
                    val fret = voicing.frets[i]
                    val finger = voicing.fingerNumbers[i]

                    assertTrue("Fret in voicing ${voicing.id} at string $i must be >= -1", fret >= -1)
                    assertTrue("Finger in voicing ${voicing.id} at string $i must be in 0..4", finger in 0..4)

                    if (fret <= 0) {
                        assertEquals("Open or muted string in voicing ${voicing.id} must have finger 0", 0, finger)
                    } else {
                        assertTrue("Fretted string in voicing ${voicing.id} must have finger 1..4", finger in 1..4)
                    }
                }

                assertTrue("Base fret in voicing ${voicing.id} must be >= 1", voicing.baseFret >= 1)
            }
        }
    }

    @Test
    fun testStrengthenedBarreValidationAndInterpretation() {
        for (entry in ChordLibraryCatalog.ENTRIES) {
            for (voicing in entry.voicings) {
                for (barre in voicing.barres) {
                    assertTrue("Barre fret in ${voicing.id} must be >= 1", barre.fret >= 1)
                    assertTrue("Barre firstStringIndex in ${voicing.id} must be >= 0", barre.firstStringIndex >= 0)
                    assertTrue("Barre lastStringIndex in ${voicing.id} must be <= 5", barre.lastStringIndex <= 5)
                    assertTrue(
                        "Barre first <= last in ${voicing.id}",
                        barre.firstStringIndex <= barre.lastStringIndex
                    )
                    assertTrue("Barre fingerNumber in ${voicing.id} must be 1..4", barre.fingerNumber in 1..4)

                    // A barre represents continuous finger contact across a string range.
                    // Other fingers may press higher frets on strings within that range.
                    for (s in barre.firstStringIndex..barre.lastStringIndex) {
                        val stringFret = voicing.frets[s]
                        val stringFinger = voicing.fingerNumbers[s]

                        // 1. Every string in the barre range must have a fret >= barre.fret
                        assertTrue(
                            "String $s in barre range for ${voicing.id} must have fret >= barre.fret (${barre.fret}) but was $stringFret",
                            stringFret >= barre.fret
                        )

                        // 2. When a string's fret equals barre.fret, its finger number must equal barre.fingerNumber
                        if (stringFret == barre.fret) {
                            assertEquals(
                                "String $s fretted at barre.fret (${barre.fret}) in ${voicing.id} must use barre.fingerNumber (${barre.fingerNumber})",
                                barre.fingerNumber,
                                stringFinger
                            )
                        }

                        // 3. Strings fretted above the barre fret must use a different finger number
                        if (stringFret > barre.fret) {
                            assertNotEquals(
                                "String $s fretted above barre.fret (${barre.fret}) at $stringFret in ${voicing.id} must NOT use barre.fingerNumber (${barre.fingerNumber})",
                                barre.fingerNumber,
                                stringFinger
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun testPitchClassCalculationsForEveryVoicing() {
        val openPitchClasses = ChordLibraryCatalog.OPEN_PITCH_CLASSES_LOW_TO_HIGH // [4, 9, 2, 7, 11, 4]

        for (entry in ChordLibraryCatalog.ENTRIES) {
            val expectedSet = entry.chordTonePitchClasses.toSet()

            for (voicing in entry.voicings) {
                val calculatedSet = mutableSetOf<Int>()

                for (i in 0 until 6) {
                    val fret = voicing.frets[i]
                    if (fret >= 0) {
                        val pitchClass = (openPitchClasses[i] + fret) % 12
                        calculatedSet.add(pitchClass)
                    }
                }

                assertEquals(
                    "Voicing ${voicing.id} calculated pitch classes must match entry expected pitch classes",
                    expectedSet,
                    calculatedSet
                )
            }
        }
    }

    @Test
    fun testDistinctionBetweenAdd9Sus2Sus4Dominant7AndMajor7AcrossAll12Roots() {
        val allRoots = listOf("A", "Bb", "B", "C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab")

        for (root in allRoots) {
            val add9 = ChordLibraryCatalog.getEntry(root, "ADD9")!!
            val sus2 = ChordLibraryCatalog.getEntry(root, "SUS2")!!
            val sus4 = ChordLibraryCatalog.getEntry(root, "SUS4")!!
            val dom7 = ChordLibraryCatalog.getEntry(root, "DOMINANT_7")!!
            val maj7 = ChordLibraryCatalog.getEntry(root, "MAJOR_7")!!

            val rootPitch = add9.rootPitchClass
            val majorThird = (rootPitch + 4) % 12
            val secondPitch = (rootPitch + 2) % 12
            val fourthPitch = (rootPitch + 5) % 12
            val dom7Pitch = (rootPitch + 10) % 12
            val maj7Pitch = (rootPitch + 11) % 12

            // Add9 MUST contain Major 3rd
            assertTrue("Add9 for $root must contain major third", add9.chordTonePitchClasses.contains(majorThird))
            assertTrue("Add9 for $root must contain second", add9.chordTonePitchClasses.contains(secondPitch))

            // Sus2 MUST contain 2nd, but NOT Major 3rd
            assertTrue("Sus2 for $root must contain second", sus2.chordTonePitchClasses.contains(secondPitch))
            assertFalse("Sus2 for $root must NOT contain major third", sus2.chordTonePitchClasses.contains(majorThird))

            // Sus4 MUST contain 4th, but NOT Major 3rd
            assertTrue("Sus4 for $root must contain fourth", sus4.chordTonePitchClasses.contains(fourthPitch))
            assertFalse("Sus4 for $root must NOT contain major third", sus4.chordTonePitchClasses.contains(majorThird))

            // Dominant 7 MUST contain b7 (10 semitones)
            assertTrue("Dom7 for $root must contain minor 7th", dom7.chordTonePitchClasses.contains(dom7Pitch))

            // Major 7 MUST contain 7 (11 semitones)
            assertTrue("Maj7 for $root must contain major 7th", maj7.chordTonePitchClasses.contains(maj7Pitch))
        }
    }

    @Test
    fun testPhysicalPlayTestProvenanceAndReviewRequired() {
        for (entry in ChordLibraryCatalog.ENTRIES) {
            for (voicing in entry.voicings) {
                assertEquals("PENDING", voicing.physicalPlayTest)
                assertEquals("REVIEW_REQUIRED", voicing.fingerPlacementReview)
            }
        }
    }

    @Test
    fun testSectionAndRootLookups() {
        val aSectionEntries = ChordLibraryCatalog.getEntriesForSection("A")
        assertEquals(14, aSectionEntries.size) // A (7) + Bb (7)

        val bSectionEntries = ChordLibraryCatalog.getEntriesForSection("B")
        assertEquals(7, bSectionEntries.size) // B (7)

        val cEntries = ChordLibraryCatalog.getEntriesForRoot("C")
        assertEquals(7, cEntries.size)

        val cSharpEntries = ChordLibraryCatalog.getEntriesForRoot("C#")
        assertEquals(7, cSharpEntries.size)

        val cSharpByAlias = ChordLibraryCatalog.getEntriesForRoot("Db")
        assertEquals(7, cSharpByAlias.size)
        assertEquals(cSharpEntries, cSharpByAlias)

        val cMajor = ChordLibraryCatalog.getEntry("C", "MAJOR")
        assertNotNull(cMajor)
        assertEquals("C Major", cMajor!!.fullName)
    }
}
