package com.citybus.service;

import com.citybus.entity.Notification;
import com.citybus.entity.User;
import com.citybus.repository.NotificationRepository;
import com.citybus.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class NotificationServiceTest {

    @Test
    void masksSensitiveContent() {
        NotificationRepository repo = Mockito.mock(NotificationRepository.class);
        UserRepository userRepository = Mockito.mock(UserRepository.class);
        NotificationService service = new NotificationService(repo, userRepository);
        User user = new User();
        user.setId(99L);
        when(userRepository.findById(99L)).thenReturn(java.util.Optional.of(user));

        service.createNotification(99L, "REMINDER", "Ticket 1234567890 confirmed", "HIGH");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        Mockito.verify(repo).save(captor.capture());
        assertThat(captor.getValue().getDesensitizedContent()).contains("***");
    }
}
