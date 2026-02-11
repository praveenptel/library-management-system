package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.WishlistDTOs;
import com.library.service.WishlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping
    public ResponseEntity<ApiResponse<WishlistDTOs.WishlistResponse>> addToWishlist(
            @Valid @RequestBody WishlistDTOs.WishlistRequest request) {
        WishlistDTOs.WishlistResponse response = wishlistService.addToWishlist(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @DeleteMapping("/books/{bookId}/users/{userId}")
    public ResponseEntity<ApiResponse<Void>> removeFromWishlist(
            @PathVariable Long bookId,
            @PathVariable Long userId) {
        wishlistService.removeFromWishlist(bookId, userId);
        return ResponseEntity.ok(ApiResponse.success("Book removed from wishlist", null));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<List<WishlistDTOs.WishlistResponse>>> getUserWishlist(
            @PathVariable Long userId) {
        List<WishlistDTOs.WishlistResponse> response = wishlistService.getUserWishlist(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/books/{bookId}")
    public ResponseEntity<ApiResponse<List<WishlistDTOs.WishlistResponse>>> getBookWishlist(
            @PathVariable Long bookId) {
        List<WishlistDTOs.WishlistResponse> response = wishlistService.getBookWishlist(bookId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
