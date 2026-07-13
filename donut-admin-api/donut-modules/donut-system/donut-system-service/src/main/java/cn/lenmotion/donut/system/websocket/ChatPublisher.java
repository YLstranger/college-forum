package cn.lenmotion.donut.system.websocket;

import cn.lenmotion.donut.core.constants.BaseConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatPublisher {

    private final RedissonClient redissonClient;

    public void publish(ChatSocketPayload payload) {
        log.info("publish chat payload: {}", payload);
        RTopic topic = redissonClient.getTopic(BaseConstants.CHAT_REDIS_TOPIC);
        topic.publish(payload);
    }
}
