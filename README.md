# Stream Forge — HLS Adaptive Video Streaming Engine

Production-grade microservices platform for uploading, transcoding, and securely streaming video with adaptive quality (HLS).

## High Level Diagram
![image alt](https://raw.githubusercontent.com/NaumanHussain00/StreamForge/refs/heads/main/Stream%20Forge%20HLD.png)

## What this project does

When an admin uploads a video, the platform automatically:

1. Stores the raw file in **AWS S3**
2. Publishes a Kafka event (`video.uploaded`)
3. Encodes the video with **FFmpeg** into **1080p / 720p / 480p / 360p**
4. Generates HLS playlists and segment files
5. Uploads encoded artifacts to S3
6. Publishes `video.encoded`
7. Updates movie metadata and enables secure playback

Users receive a signed HLS stream URL, and a custom player handles playback with bitrate switching.

## Architecture overview

```text
Admin adds movie ──> Content Service ──> MySQL

Admin uploads video ──> Video Service ──> S3 (raw)
                                         │
                                         └─> Kafka: video.uploaded
                                                  │
                                                  v
                                          Encoding Service
                                                  │
                         FFmpeg: 1080p / 720p / 480p / 360p + HLS
                                                  │
                                       Upload encoded files to S3
                                                  │
                                         Kafka: video.encoded
                                                  │
                           ┌──────────────────────┴──────────────────────┐
                           v                                             v
                    Content Service                              Streaming Service
                updates movie + HLS URL                      caches playlist key (Redis)
                                                                    │
User plays movie ────────────────────────────────────────────────────┘
                     Streaming Service signs HLS playlist + segments
```

## Services

| Service | Port | Responsibility |
|---|---:|---|
| content-service | 8081 | Movie catalog, search, genres, metadata updates |
| video-service | 8082 | Video upload to S3, publish upload event |
| encoding-service | 8083 | FFmpeg transcoding, HLS generation, publish encoded event |
| streaming-service | 8084 | Signed streaming URLs, signed playlists, Redis integration |

## Tech stack

- **Spring Boot 3.2** (microservices)
- **Apache Kafka** (event-driven flow)
- **AWS S3** (raw + encoded video storage)
- **FFmpeg** (multi-quality transcoding + HLS packaging)
- **Redis** (streaming metadata/cache)
- **MySQL** (catalog and movie state)
- **Docker Compose** (infrastructure)
- **HLS.js** (browser playback)

## Prerequisites

- Java 17
- Maven
- Docker Desktop
- FFmpeg
- AWS account + S3 bucket

### Install FFmpeg

**Windows**
```bash
winget install ffmpeg
```

**macOS**
```bash
brew install ffmpeg
```

Verify:
```bash
ffmpeg -version
```

## AWS setup

1. Create an S3 bucket (example: `my-streaming-videos`)
2. Configure bucket permissions according to your security policy
3. Create an IAM user for the app with required S3 permissions
4. Generate access keys and store them securely

## Configuration

Set AWS properties in these services:

- `video-service`
- `encoding-service`
- `streaming-service`

Example (`application.yml`):

```yaml
aws:
  access-key: YOUR_ACCESS_KEY
  secret-key: YOUR_SECRET_KEY
  region: YOUR_REGION
  s3:
    bucket-name: YOUR_BUCKET_NAME
```

## Run locally

### 1. Start infrastructure

```bash
docker-compose up -d
```

Wait ~30 seconds for Kafka initialization.

### 2. Start services (4 terminals)

```bash
# Terminal 1
cd content-service && mvn spring-boot:run

# Terminal 2
cd video-service && mvn spring-boot:run

# Terminal 3
cd encoding-service && mvn spring-boot:run

# Terminal 4
cd streaming-service && mvn spring-boot:run
```

## End-to-end test flow

### 1) Add movie

`POST http://localhost:8081/api/v1/movies`

```json
{
  "title": "Inception",
  "description": "A mind bending thriller",
  "genre": "SCI_FI",
  "director": "Christopher Nolan",
  "cast": "Leonardo DiCaprio",
  "releaseYear": 2010,
  "rating": 8.8,
  "durationMinutes": 148
}
```

Save the returned `id`.

### 2) Upload video

`POST http://localhost:8082/api/v1/videos/upload/{movieId}` (multipart file)

### 3) Observe encoding

Encoding service should process all target profiles, generate master playlist, upload artifacts, and publish `video.encoded`.

### 4) Verify movie status

`GET http://localhost:8081/api/v1/movies/{movieId}`

Expected state includes:
- `"videoStatus": "READY"`
- `"hlsUrl": ".../master.m3u8"`

### 5) Request stream URL

`GET http://localhost:8084/api/v1/stream/{movieId}`

### 6) Play in custom player

Open `player.html`, enter movie ID, and start playback.

## Custom player note

This platform signs HLS requests per segment. Generic third-party test players may fail because they do not call your signing flow. Use the included player implementation.

## Project structure

```text
netflix-streaming-platform/
├── content-service/
├── video-service/
├── encoding-service/
├── streaming-service/
├── player.html
├── docker-compose.yml
└── README.md
```

## Kafka topics

| Topic | Publisher | Consumers |
|---|---|---|
| `video.uploaded` | video-service | encoding-service, content-service |
| `video.encoded` | encoding-service | streaming-service, content-service |

## Security model

- Private S3 bucket for video assets
- Signed URL access for HLS resources
- Expiring links (default: 60 minutes)
- Raw uploads remain non-public

## API summary

### Content Service (8081)
- `POST /api/v1/movies`
- `GET /api/v1/movies`
- `GET /api/v1/movies/{id}`
- `GET /api/v1/movies/genre/{genre}`
- `GET /api/v1/movies/search`

### Video Service (8082)
- `POST /api/v1/videos/upload/{movieId}`

### Streaming Service (8084)
- `GET /api/v1/stream/{movieId}`
- `GET /api/v1/stream/{movieId}/playlist`

## Core concepts demonstrated

- HLS packaging and playback
- Multi-bitrate transcoding with FFmpeg
- Secure S3 delivery via signed URLs
- Event-driven media pipeline with Kafka
- Redis-backed streaming metadata/cache
