package io.github.chrislo27.rhre3.sfxdb.adt

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonPropertyOrder
import io.github.chrislo27.rhre3.sfxdb.BaseBpmRules
import io.github.chrislo27.rhre3.sfxdb.CuePickerBehavior
import io.github.chrislo27.rhre3.sfxdb.Language
import io.github.chrislo27.rhre3.sfxdb.Series
import io.github.chrislo27.rhre3.sfxdb.StretchBehavior


interface JsonStruct

class Game(
    var id: String,
    var name: String,
    var series: Series,

    @JsonInclude(JsonInclude.Include.CUSTOM, valueFilter = LanguageFilter::class) var language: Language = Language.NONE,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var group: String? = null,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var groupDefault: Boolean = false,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var priority: Int = 0,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var gameOrder: Int = -1,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var searchHints: MutableList<String>? = null,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var noDisplay: Boolean = false,
    @JsonInclude(JsonInclude.Include.CUSTOM, valueFilter = CuesAtBottomFilter::class) var cuesAtBottom: Boolean = true,

    var objects: MutableList<Datamodel>
) : JsonStruct

class CuePointer(
        var id: String,
        @JsonInclude(JsonInclude.Include.ALWAYS) var beat: Float = Float.MIN_VALUE,
        @JsonInclude(JsonInclude.Include.NON_DEFAULT) var duration: Float = 0f,
        @JsonInclude(JsonInclude.Include.NON_DEFAULT) var semitone: Int = 0,
        @JsonInclude(JsonInclude.Include.CUSTOM, valueFilter = VolumeFilter::class) var volume: Int = 100,
        @JsonInclude(JsonInclude.Include.NON_DEFAULT) var ignorePitching:Boolean = false,
        @JsonInclude(JsonInclude.Include.NON_DEFAULT) var hideWhenInternal:Boolean = false,
        @JsonInclude(JsonInclude.Include.CUSTOM, valueFilter = StretchBehaviorFilter::class) var stretchBehavior: StretchBehavior = StretchBehavior.STAY,
        @JsonInclude(JsonInclude.Include.NON_DEFAULT) var track: Int = 0,
        @JsonInclude(JsonInclude.Include.NON_EMPTY) var metadata: MutableMap<String, Any?>? = null
) : JsonStruct {
    fun copy(id: String = this.id, beat: Float = this.beat, duration: Float = this.duration, semitone: Int = this.semitone, volume: Int = this.volume, track: Int = this.track, metadata: MutableMap<String, Any?>? = this.metadata): CuePointer {
        return CuePointer(
            id, beat, duration, semitone, volume,
            ignorePitching, hideWhenInternal, stretchBehavior,
            track, metadata?.toMutableMap())
    }
}

@JsonPropertyOrder("type", "id", "name", "cuePickerBehavior", "deprecatedIDs", "subtext")
abstract class Datamodel(@JsonInclude(JsonInclude.Include.ALWAYS) var type: String,
                         @JsonInclude(JsonInclude.Include.ALWAYS) var id: String,
                         @JsonInclude(JsonInclude.Include.ALWAYS) var name: String,
                         @field:JsonInclude(JsonInclude.Include.CUSTOM, valueFilter = CuePickerBehaviorFilter::class) var cuePickerBehavior: CuePickerBehavior = CuePickerBehavior.DEFAULT,
                         @JsonInclude(JsonInclude.Include.ALWAYS) var deprecatedIDs: MutableList<String>,
                         @field:JsonInclude(JsonInclude.Include.NON_EMPTY) var subtext: String
                        // @Field here is used cause without it anything that inherits this just doesn't respect the inclusion behavior

) : JsonStruct {
    abstract fun copy(): Datamodel
}

abstract class MultipartDatamodel(type: String, id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String,
                                  var cues: MutableList<CuePointer>) : Datamodel(type, id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    protected fun getCopyOfCues(): MutableList<CuePointer> = cues.map { it.copy() }.toMutableList()
}

class Cue(
    id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String,
    var duration: Float,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var stretchable: Boolean = false,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var repitchable: Boolean = false,
    @JsonInclude(JsonInclude.Include.CUSTOM, valueFilter = CueFileExtFilter::class) var fileExtension: String = "ogg",
    @JsonInclude(JsonInclude.Include.NON_EMPTY) var introSound: String? = null,
    @JsonInclude(JsonInclude.Include.NON_EMPTY) var endingSound: String? = null,
    @JsonInclude(JsonInclude.Include.NON_EMPTY) var responseIDs: MutableList<String>? = null,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var baseBpm: Float = 0f,
    @JsonInclude(JsonInclude.Include.CUSTOM, valueFilter = UseTimeStretchingFilter::class) var useTimeStretching: Boolean = true,
    @JsonInclude(JsonInclude.Include.CUSTOM, valueFilter = BaseBpmRulesFilter::class) var baseBpmRules: BaseBpmRules = BaseBpmRules.ALWAYS,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var loops: Boolean = false,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var stopAtEnd: Boolean = false,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var earliness: Float = 0f,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var loopStart: Float = 0f,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var loopEnd: Float = 0f,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var pitchBending: Boolean = false,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var writtenPitch: Int = 0,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var randomPitchLowCents: Int = 0,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var randomPitchHighCents: Int = 0
) : Datamodel("cue", id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    override fun copy(): Datamodel {
        return Cue(id, name, cuePickerBehavior, deprecatedIDs, subtext, duration, stretchable, repitchable, fileExtension, introSound,
            endingSound, responseIDs?.toMutableList(), baseBpm, useTimeStretching, baseBpmRules, loops, stopAtEnd, earliness,
            loopStart, loopEnd, pitchBending, writtenPitch, randomPitchLowCents, randomPitchHighCents)
    }
}

@JsonPropertyOrder("type", "id", "name", "deprecatedIDs", "stretchable", "cues")
class Pattern(
        id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String,
        cues: MutableList<CuePointer>,
        @JsonInclude(JsonInclude.Include.NON_DEFAULT) var stretchable: Boolean = false
) : MultipartDatamodel("pattern", id, name, cuePickerBehavior, deprecatedIDs, subtext, cues) {
    override fun copy(): Datamodel {
        return Pattern(id, name, cuePickerBehavior, deprecatedIDs, subtext, getCopyOfCues(), stretchable)
    }
}
@JsonPropertyOrder("type", "id", "name", "deprecatedIDs", "stretchable", "cues", "duration")
class MultiCue(
    id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String,
    cues: MutableList<CuePointer>,
    var duration: Float,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var height: Float = 1f,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var stretchable: Boolean = false,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var canSplit: Boolean = false,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var shouldCrop: Boolean = false,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var minLength: Float = 0.125f,
    @JsonInclude(JsonInclude.Include.NON_DEFAULT) var maxLength: Float = 0f
) : MultipartDatamodel("multiCue", id, name, cuePickerBehavior, deprecatedIDs, subtext, cues) {
    override fun copy(): Datamodel {
        return MultiCue(id, name, cuePickerBehavior, deprecatedIDs, subtext, getCopyOfCues(), duration, height, stretchable, canSplit, shouldCrop, minLength, maxLength)
    }
}

@JsonPropertyOrder("type", "id", "name", "deprecatedIDs", "distance", "stretchable", "cues")
class Equidistant(
        id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String,
        cues: MutableList<CuePointer>,
        var distance: Float = 0f,
        var stretchable: Boolean = false
) : MultipartDatamodel("equidistant", id, name, cuePickerBehavior, deprecatedIDs, subtext, cues) {
    override fun copy(): Datamodel {
        return Equidistant(id, name, cuePickerBehavior, deprecatedIDs, subtext, getCopyOfCues(), distance, stretchable)
    }
}

@JsonPropertyOrder("type", "id", "name", "deprecatedIDs", "defaultDuration", "cues")
class KeepTheBeat(
        id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String,
        cues: MutableList<CuePointer>,
        var defaultDuration: Float = 0f
) : MultipartDatamodel("keepTheBeat", id, name, cuePickerBehavior, deprecatedIDs, subtext, cues) {
    override fun copy(): Datamodel {
        return KeepTheBeat(id, name, cuePickerBehavior, deprecatedIDs, subtext, getCopyOfCues(), defaultDuration)
    }
}

@JsonPropertyOrder("type", "id", "name", "deprecatedIDs", "responseIDs", "stretchable", "cues")
class RandomCue(
        id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String,
        cues: MutableList<CuePointer>,
        @JsonInclude(JsonInclude.Include.NON_EMPTY) var responseIDs: List<String>? = null,
        @JsonInclude(JsonInclude.Include.NON_EMPTY) var stretchable: Boolean = false
) : MultipartDatamodel("randomCue", id, name, cuePickerBehavior, deprecatedIDs, subtext, cues) {
    override fun copy(): Datamodel {
        return RandomCue(id, name, cuePickerBehavior, deprecatedIDs, subtext, getCopyOfCues(), responseIDs?.toList(), stretchable)
    }
}

class SubtitleEntity(
        id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String,
        @JsonInclude(JsonInclude.Include.NON_EMPTY) var subtitleType: String? = null
) : Datamodel("subtitleEntity", id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    override fun copy(): Datamodel {
        return SubtitleEntity(id, name, cuePickerBehavior, deprecatedIDs, subtext, subtitleType)
    }
}

class EndRemixEntity(id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String)
    : Datamodel("endEntity", id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    override fun copy(): Datamodel {
        return EndRemixEntity(id, name, cuePickerBehavior, deprecatedIDs, subtext)
    }
}

class ShakeEntity(id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String)
    : Datamodel("shakeEntity", id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    override fun copy(): Datamodel {
        return ShakeEntity(id, name, cuePickerBehavior, deprecatedIDs, subtext)
    }
}

class TextureEntity(id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String)
    : Datamodel("textureEntity", id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    override fun copy(): Datamodel {
        return TextureEntity(id, name, cuePickerBehavior, deprecatedIDs, subtext)
    }
}

class TapeMeasure(id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String)
    : Datamodel("tapeMeasure", id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    override fun copy(): Datamodel {
        return TapeMeasure(id, name, cuePickerBehavior, deprecatedIDs, subtext)
    }
}

class PlayalongEntity(id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String,
                      var stretchable: Boolean, var method: String, var input: String)
    : Datamodel("playalongEntity", id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    override fun copy(): Datamodel {
        return PlayalongEntity(id, name, cuePickerBehavior, deprecatedIDs, subtext, stretchable, method, input)
    }
}

class MusicDistortEntity(id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String)
    : Datamodel("musicDistortEntity", id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    override fun copy(): Datamodel {
        return MusicDistortEntity(id, name, cuePickerBehavior, deprecatedIDs, subtext)
    }
}

class PitchBenderEntity(id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String)
    : Datamodel("pitchBenderEntity", id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    override fun copy(): Datamodel {
        return PitchBenderEntity(id, name, cuePickerBehavior, deprecatedIDs, subtext)
    }
}

class PitchDependentEntity(id: String, name: String, cuePickerBehavior: CuePickerBehavior, deprecatedIDs: MutableList<String>, subtext: String,
                           var intervals: MutableMap<String, String>,
                           @JsonInclude(JsonInclude.Include.NON_EMPTY) var responseIDs: List<String>? = null)
    : Datamodel("pitchDependent", id, name, cuePickerBehavior, deprecatedIDs, subtext) {
    override fun copy(): Datamodel {
        return PitchDependentEntity(id, name, cuePickerBehavior, deprecatedIDs, subtext, intervals.toMutableMap(), responseIDs?.toList())
    }
}