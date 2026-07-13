package cn.lenmotion.donut.system.websocket;

import cn.lenmotion.donut.core.constants.BaseConstants;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RTopic;
import org.redisson.api.RedissonClient;
import org.redisson.api.listener.MessageListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatRedisMessageListener implements MessageListener<ChatSocketPayload> {

    private final ChatWebsocketEndpoint chatWebsocketEndpoint;
    private final RedissonClient redissonClient;

    @PostConstruct
    public void init() {
        RTopic topic = redissonClient.getTopic(BaseConstants.CHAT_REDIS_TOPIC);
        topic.addListener(ChatSocketPayload.class, this);
        log.info("chat websocket 订阅者已初始化");
    }

    @PreDestroy
    public void destroy() {
        RTopic topic = redissonClient.getTopic(BaseConstants.CHAT_REDIS_TOPIC);
        topic.removeListener(this);
        log.info("chat websocket 订阅者已销毁");
    }

    @Override
    public void onMessage(CharSequence channel, ChatSocketPayload payload) {
        log.info("received chat payload: channel={}, payload={}", channel, payload);
        if (payload == null || payload.getUserId() == null || payload.getEvent() == null) {
            return;
        }
        chatWebsocketEndpoint.sendMessage(payload.getEvent(), payload.getUserId());
    }
}
