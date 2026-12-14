# Image Vocabulary Saga

Critical flow:

```text
POST /saga/image-vocabulary
  -> ImageVocabularySaga
  -> ai-participant-service
  -> content-service
  -> complete-learning-orchestrator event
```

## Tram Channels

| Step | Channel | Command | Success reply | Failure reply |
| --- | --- | --- | --- | --- |
| Detect image | `ai-participant-service` | `DetectImageCommand` | `DetectImageSuccess` | `DetectImageFail` |
| Resolve vocabulary | `content-service` | `ResolveVocabularyCommand` | `ResolveVocabularySuccess` | `ResolveVocabularyFail` |

Luồng nhận diện chỉ xem trước, chưa lưu vào kho từ của người dùng. Khi người dùng chọn lưu,
app gọi `POST /saga/vocabulary` với `source: "IMAGE"` và dùng `VocabularyCreationSaga` hiện có.
Xem [luồng lưu từ nhận diện](image-vocabulary-save.md).

Completion events are published to `complete-learning-orchestrator`.

## Request

```json
{
  "userId": 123,
  "imageUrl": "https://example.com/photo.jpg"
}
```

## Expected Success Response

```json
{
  "success": true,
  "message": "ImageVocabularySaga completed successfully",
  "sagaId": "saga-id",
  "labels": [
    {"label": "chair", "confidence": 0.91}
  ],
  "vocabularies": [
    {
      "wordId": 1,
      "word": "chair",
      "ipa": "/tser/",
      "vietnameseMeaning": "cai ghe",
      "partOfSpeech": "noun",
      "example": "This is a chair.",
      "audioUrl": "https://example.com/chair.mp3",
      "cefr": "A1"
    }
  ],
  "addedWordIds": [1]
}
```

Gamification, notification, and analytics should subscribe to downstream success events instead of being part of this critical saga.
