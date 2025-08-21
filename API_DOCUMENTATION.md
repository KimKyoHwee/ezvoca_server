# 📖 EZ Voca Backend API Documentation

**Version**: 1.0.0  
**Last Updated**: 2025-08-21  
**Server Status**: ✅ Ready for Integration  

## 🚀 Quick Start

### Server Information
- **Base URL**: `http://localhost:8080`
- **Health Check**: `GET /api/health`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html` 
- **Start Server**: `./gradlew bootRun`

### Authentication
- **Type**: JWT Bearer Token
- **Header**: `Authorization: Bearer {jwt_token}`
- **Public Endpoints**: `/api/auth/**`, `/api/health`

---

## 🔐 Authentication APIs

### 1. OAuth Login
소셜 로그인을 통한 사용자 인증

```http
POST /api/auth/oauth/{provider}
Content-Type: application/json
```

**Parameters:**
- `provider`: `google`, `apple`, `kakao`

**Request Body:**
```json
{
  "email": "user@example.com",
  "name": "John Doe",
  "id": "google_user_id_12345",
  "picture": "https://profile-image-url.com/photo.jpg"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe",
    "provider": "google",
    "profileImageUrl": "https://profile-image-url.com/photo.jpg"
  }
}
```

### 2. Get Current User
현재 로그인된 사용자 정보 조회

```http
GET /api/auth/me
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**
```json
{
  "user": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe",
    "provider": "google",
    "profileImageUrl": "https://profile-image-url.com/photo.jpg",
    "createdAt": "2025-08-21T10:30:00"
  }
}
```

### 3. Refresh Token
JWT 토큰 갱신

```http
POST /api/auth/refresh
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

---

## 📚 Words APIs

### 1. Get Words List
단어 목록 조회 (페이지네이션, 필터링 지원)

```http
GET /api/words?page=0&size=20&difficultyLevel=1&keyword=example
Authorization: Bearer {jwt_token}
```

**Query Parameters:**
- `page` (optional): 페이지 번호 (default: 0)
- `size` (optional): 페이지 크기 (default: 20) 
- `difficultyLevel` (optional): 난이도 필터 (1-5)
- `keyword` (optional): 검색 키워드

**Response (200 OK):**
```json
{
  "words": [
    {
      "id": 1,
      "word": "example",
      "pronunciation": "/ɪɡˈzæmpəl/",
      "partOfSpeech": "noun",
      "definition": "A thing characteristic of its kind or illustrating a general rule.",
      "difficultyLevel": 2,
      "frequencyRank": 1500,
      "audioUrl": null
    }
  ],
  "page": 0,
  "size": 20,
  "total": 1000
}
```

### 2. Get Word Details
단어 상세 정보 조회 (예문, 동의어 포함)

```http
GET /api/words/{id}
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "word": "example",
  "pronunciation": "/ɪɡˈzæmpəl/",
  "partOfSpeech": "noun", 
  "definition": "A thing characteristic of its kind or illustrating a general rule.",
  "difficultyLevel": 2,
  "frequencyRank": 1500,
  "audioUrl": null,
  "examples": [
    {
      "id": 1,
      "sentence": "This is a good example of modern architecture.",
      "translation": "이것은 현대 건축의 좋은 예입니다.",
      "source": "Cambridge Dictionary"
    }
  ],
  "synonyms": [
    {
      "id": 1,
      "synonym": "instance"
    },
    {
      "id": 2,
      "synonym": "sample"
    }
  ]
}
```

### 3. Get Word Audio
단어 발음 오디오 URL 조회

```http
GET /api/words/{id}/audio
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**
```json
{
  "audioUrl": "https://s3.amazonaws.com/ezvoca-audio/example.mp3?AWSAccessKeyId=...",
  "word": "example",
  "expiresIn": 3600
}
```

---

## 📖 Study APIs

### 1. Get Daily Study Set
오늘의 학습 세트 조회

```http
GET /api/daily-sets
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**
```json
{
  "dailySet": {
    "id": 1,
    "name": "Daily Set 2025-08-21",
    "description": "Today's vocabulary practice",
    "targetDate": "2025-08-21",
    "difficultyLevel": 2,
    "wordCount": 10,
    "words": [
      {
        "id": 1,
        "word": "example",
        "pronunciation": "/ɪɡˈzæmpəl/",
        "partOfSpeech": "noun",
        "definition": "A thing characteristic of its kind...",
        "difficultyLevel": 2,
        "orderIndex": 1,
        "cardStatus": "NEW",
        "isDue": true
      }
    ]
  }
}
```

### 2. Submit Review
학습 결과 제출 (SM-2 알고리즘 적용)

```http
POST /api/reviews
Authorization: Bearer {jwt_token}
Content-Type: application/json
```

**Request Body:**
```json
{
  "wordId": 1,
  "rating": 3,
  "responseTimeMs": 2500
}
```

**Rating Values:**
- `1`: Again (incorrect, need immediate review)
- `2`: Hard (correct but difficult) 
- `3`: Good (correct with normal effort)
- `4`: Easy (correct with ease)

**Response (200 OK):**
```json
{
  "success": true,
  "card": {
    "id": 1,
    "status": "LEARNING",
    "easeFactor": 2.50,
    "intervalDays": 6,
    "repetitions": 1,
    "nextDueAt": "2025-08-22T10:00:00"
  },
  "review": {
    "id": 1,
    "rating": 3,
    "reviewedAt": "2025-08-21T22:00:00"
  }
}
```

### 3. Mark as Leech
어려운 단어로 표시

```http
POST /api/leech/{wordId}
Authorization: Bearer {jwt_token}
```

**Response (200 OK):**
```json
{
  "success": true,
  "card": {
    "id": 1,
    "status": "LEECH",
    "wordId": 1,
    "word": "example"
  },
  "message": "Card marked as leech"
}
```

---

## 📊 Statistics APIs

### 1. Get User Counters
사용자 학습 통계 조회

```http
GET /api/me/counters?exclude=reviewsToday,averageRating
Authorization: Bearer {jwt_token}
```

**Query Parameters:**
- `exclude` (optional): 제외할 카운터 목록 (쉼표로 구분)

**Available Counters:**
- `totalCards`, `newCards`, `learningCards`, `reviewCards`, `leechCards`
- `dueCards`, `reviewsToday`, `correctReviews`, `incorrectReviews`, `averageRating`

**Response (200 OK):**
```json
{
  "counters": {
    "totalCards": 150,
    "newCards": 20,
    "learningCards": 45,
    "reviewCards": 80,
    "leechCards": 5,
    "dueCards": 25,
    "correctReviews": 1200,
    "incorrectReviews": 300
  }
}
```

---

## ⚠️ Error Handling

### Common Error Responses

**401 Unauthorized:**
```json
{
  "error": "User not authenticated"
}
```

**403 Forbidden:**
```json
{
  "error": "Access denied"
}
```

**404 Not Found:**
```json
{
  "error": "Resource not found"
}
```

**500 Internal Server Error:**
```json
{
  "error": "Internal server error: {details}"
}
```

---

## 🔧 Integration Guide

### Flutter/Dart Example

```dart
import 'package:dio/dio.dart';

class ApiClient {
  static const String baseUrl = 'http://localhost:8080';
  static const String apiPrefix = '/api';
  
  final Dio _dio = Dio();
  String? _token;

  // Set JWT token
  void setToken(String token) {
    _token = token;
    _dio.options.headers['Authorization'] = 'Bearer $token';
  }

  // OAuth Login
  Future<Map<String, dynamic>> oauthLogin(String provider, Map<String, dynamic> userData) async {
    final response = await _dio.post(
      '$baseUrl$apiPrefix/auth/oauth/$provider',
      data: userData,
    );
    return response.data;
  }

  // Get Daily Sets
  Future<Map<String, dynamic>> getDailySets() async {
    final response = await _dio.get('$baseUrl$apiPrefix/daily-sets');
    return response.data;
  }

  // Submit Review
  Future<Map<String, dynamic>> submitReview({
    required int wordId,
    required int rating,
    int? responseTimeMs,
  }) async {
    final response = await _dio.post(
      '$baseUrl$apiPrefix/reviews',
      data: {
        'wordId': wordId,
        'rating': rating,
        'responseTimeMs': responseTimeMs,
      },
    );
    return response.data;
  }
}
```

### JavaScript/React Example

```javascript
const API_BASE_URL = 'http://localhost:8080/api';

class ApiClient {
  constructor() {
    this.token = null;
  }

  setToken(token) {
    this.token = token;
  }

  async request(endpoint, options = {}) {
    const url = `${API_BASE_URL}${endpoint}`;
    const config = {
      headers: {
        'Content-Type': 'application/json',
        ...(this.token && { Authorization: `Bearer ${this.token}` }),
        ...options.headers,
      },
      ...options,
    };

    const response = await fetch(url, config);
    
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`);
    }
    
    return response.json();
  }

  // OAuth Login
  async oauthLogin(provider, userData) {
    return this.request(`/auth/oauth/${provider}`, {
      method: 'POST',
      body: JSON.stringify(userData),
    });
  }

  // Get Words
  async getWords(params = {}) {
    const query = new URLSearchParams(params);
    return this.request(`/words?${query}`);
  }

  // Submit Review
  async submitReview(wordId, rating, responseTimeMs = null) {
    return this.request('/reviews', {
      method: 'POST',
      body: JSON.stringify({
        wordId,
        rating,
        responseTimeMs,
      }),
    });
  }
}
```

---

## 📞 Support & Contact

**Issues**: GitHub Repository Issues  
**Documentation**: This file + Swagger UI  
**Development Status**: Phase 1 Complete ✅

**Next Phase**: Data seeding, environment setup, production deployment