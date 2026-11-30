package com.rabbitmq.client.impl.nio;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.MalformedFrameException;
import com.rabbitmq.client.impl.AMQCommand;

import static java.lang.String.format;

final class NioUtils {

  private NioUtils() {}

  static int framePayloadLimit(int frameMax) {
    if (frameMax <= 0) {
      return Integer.MAX_VALUE;
    } else if (frameMax < AMQP.FRAME_MIN_SIZE) {
      return AMQP.FRAME_MIN_SIZE - AMQCommand.EMPTY_FRAME_SIZE;
    } else {
      return frameMax - AMQCommand.EMPTY_FRAME_SIZE;
    }
  }

  static void enforceFrameMax(int framePayloadSize, int framePayloadLimit) throws MalformedFrameException {
    if (framePayloadSize < 0 || framePayloadSize > framePayloadLimit) {
      throw new MalformedFrameException(
          format(
              "Frame size is invalid (%d), maximum configured size is %d. "
                  + "See ConnectionFactory#setMaxInboundMessageBodySize "
                  + "if you need to increase the limit.",
              frameSizeFromPayloadSize(framePayloadSize), frameSizeFromPayloadSize(framePayloadLimit)));
    }
  }

  private static int frameSizeFromPayloadSize(int limit) {
    return limit + AMQCommand.EMPTY_FRAME_SIZE;
  }
}
