package androidx.media3.exoplayer.source;

import androidx.media3.exoplayer.upstream.Allocator;

import java.util.ArrayList;
import java.util.List;

/*
 * based on:
 *   https://github.com/androidx/media/pull/3370
 *   https://github.com/androidx/media/blob/1.12.0-rc02/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/source/SideloadedSubtitlesMediaSource.java#L134-L167
 *
 * references:
 *   https://github.com/androidx/media/blob/1.12.0-rc02/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/source/DefaultMediaSourceFactory.java#L626-L684
 *   https://github.com/androidx/media/blob/1.12.0-rc02/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/source/MediaSource.java#L188-L360
 *   https://github.com/androidx/media/raw/1.12.0-rc02/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/source/MediaPeriod.java
 *   https://github.com/androidx/media/raw/1.12.0-rc02/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/source/TimeOffsetMediaPeriod.java
 *   https://github.com/androidx/media/raw/1.12.0-rc02/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/source/WrappingMediaSource.java
 */

/**
 * A {@link WrappingMediaSource} that applies a time offset to the media periods of the wrapped
 * source.
 */
public class TimeOffsetMediaSource extends WrappingMediaSource {

  private final List<TimeOffsetMediaPeriod> activeMediaPeriods;
  private long timeOffsetUs;

  public TimeOffsetMediaSource(MediaSource mediaSource, long timeOffsetUs) {
    super(mediaSource);
    this.timeOffsetUs = timeOffsetUs;
    this.activeMediaPeriods = new ArrayList<>();
  }

  public void setTimeOffsetUs(long timeOffsetUs) {
    this.timeOffsetUs = timeOffsetUs;
    for (int i = 0; i < activeMediaPeriods.size(); i++) {
      activeMediaPeriods.get(i).updateTimeOffsetUs(timeOffsetUs);
    }
  }

  @Override
  public MediaPeriod createPeriod(MediaPeriodId id, Allocator allocator, long startPositionUs) {
    TimeOffsetMediaPeriod mediaPeriod =
        new TimeOffsetMediaPeriod(
            super.createPeriod(id, allocator, startPositionUs - timeOffsetUs), timeOffsetUs);
    activeMediaPeriods.add(mediaPeriod);
    return mediaPeriod;
  }

  @Override
  public void releasePeriod(MediaPeriod mediaPeriod) {
    TimeOffsetMediaPeriod timeOffsetMediaPeriod = (TimeOffsetMediaPeriod) mediaPeriod;
    activeMediaPeriods.remove(timeOffsetMediaPeriod);
    super.releasePeriod(timeOffsetMediaPeriod.getWrappedMediaPeriod());
  }
}
