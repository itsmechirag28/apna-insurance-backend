package com.apnainsurance.controller;

import com.apnainsurance.bo.interfaces.NotificationBO;
import com.apnainsurance.dto.response.ApiResponseDTO;
import com.apnainsurance.dto.response.NotificationResponseDTO;
import com.apnainsurance.mapper.NotificationMapper;
import com.apnainsurance.security.UserPrincipal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationBO notificationBO;
    private final NotificationMapper mapper;

    public NotificationController(NotificationBO notificationBO, NotificationMapper mapper) {
        this.notificationBO = notificationBO;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<NotificationResponseDTO>>> all(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Notifications fetched",
                mapper.toResponseDTOList(notificationBO.getUserNotifications(principal.getUserId()))));
    }

    @GetMapping("/unread")
    public ResponseEntity<ApiResponseDTO<List<NotificationResponseDTO>>> unread(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Unread notifications fetched",
                mapper.toResponseDTOList(notificationBO.getUnreadUserNotifications(principal.getUserId()))));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponseDTO<Map<String, Integer>>> unreadCount(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Unread count fetched",
                Map.of("unreadCount", notificationBO.getUnreadCount(principal.getUserId()))));
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponseDTO<Void>> markRead(
            @PathVariable Integer notificationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        notificationBO.markNotificationAsRead(notificationId, principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Marked as read", null));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponseDTO<Map<String, Integer>>> markAllRead(@AuthenticationPrincipal UserPrincipal principal) {
        int count = notificationBO.markAllNotificationsAsRead(principal.getUserId());
        return ResponseEntity.ok(ApiResponseDTO.ok("All marked as read", Map.of("markedCount", count)));
    }
}
