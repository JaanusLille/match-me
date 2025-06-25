// package com.kood.backend.controller;

// import java.util.HashMap;
// import java.util.List;
// import java.util.Map;
// import java.util.stream.Collectors;

// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.core.annotation.AuthenticationPrincipal;
// import org.springframework.web.bind.annotation.DeleteMapping;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RestController;

// import com.kood.backend.dto.UserLocationDTO;
// import com.kood.backend.dto.ChatDTOs.ConnectionDTO;
// import com.kood.backend.dto.LocationDTOs.LocationDTO;
// import com.kood.backend.mapper.ConnectionMapper;
// import com.kood.backend.mapper.LocationMapper;
// import com.kood.backend.security.UserDetailsImpl;
// import com.kood.backend.service.ChatMessageService;
// import com.kood.backend.service.ConnectionService;

// import lombok.RequiredArgsConstructor;

// @RestController
// @RequestMapping("/api/connection")
// @RequiredArgsConstructor
// public class ConnectionController {

// private final ConnectionService connectionService;
// private final ChatMessageService chatMessageService;

// @PostMapping("/create/{id}")
// public ResponseEntity<Map<String, Object>> createUserConnection(
// @AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id)
// {
// Map<String, Object> response = new HashMap<>();
// if (id == null) {
// response.put("message", "Creating userLocation failed - no location
// available");
// return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
// }
// // response.put("connection", retrievedLocation);
// response.put("message", "UserLocation successfully created for user ID: " +
// userDetails.getId());
// return ResponseEntity.status(HttpStatus.OK)
// .body(response);
// }

// @GetMapping("/getLocation/{id}")
// public ResponseEntity<Map<String, Object>>
// getMethodName(@AuthenticationPrincipal UserDetailsImpl userDetails,
// @PathVariable Long id) {
// LocationDTO retrievedLocation = locationService.getLocationById(id);
// Map<String, Object> response = new HashMap<>();
// response.put("location", retrievedLocation);
// response.put("message", "Successfully retrieved <location> with ID: " + id);
// return ResponseEntity.status(HttpStatus.OK)
// .body(response);
// }

// @GetMapping("/connections")
// public List<ConnectionDTO> getUserConnections(@RequestParam Long userId) {
// // @RequestParam Long userId asemele võib panna @AuthenticationPrincipal kui
// // kasutame Spring Security + JWT
// var connections = connectionService.findUserConnections(userId);

// return connections.stream()
// .map(conn -> {
// String preview = chatMessageService.getLastMessagePreview(conn.getId(),
// userId);
// Long unread = chatMessageService.countUnreadMessagesInConnection(conn,
// userId);
// return ConnectionMapper.toDTO(conn, preview, unread);
// })
// .collect(Collectors.toList());
// }

// @DeleteMapping("/deleteEntity/{id}")
// public ResponseEntity<Object> deleteEntityById(
// @AuthenticationPrincipal UserDetailsImpl userDetails,
// @PathVariable Long id) {
// chatMessageService.deleteChatMessageById(id);
// return ResponseEntity.status(HttpStatus.OK).body("Successfully deleted entity
// with id: " + id);
// }

// }
