from pathlib import Path
from time import monotonic_ns

import cv2
import pyautogui

pyautogui.PAUSE = 0.01
import mediapipe as mp
from mediapipe.tasks import python
from mediapipe.tasks.python import vision

model_path = Path(__file__).parent / "models" / "hand_landmarker.task"
options = vision.HandLandmarkerOptions(
    base_options=python.BaseOptions(model_asset_path=str(model_path)),
    running_mode=vision.RunningMode.VIDEO,
    num_hands=1,
)
jump_count = 0
ducking = False
ready_time = None
jump_window_ms = 900
with vision.HandLandmarker.create_from_options(options) as tracker:
    camera = cv2.VideoCapture(0)
    try:
        if not camera.isOpened():
            raise SystemExit("Could not open the webcam.")

        while True:
            success, frame = camera.read()
            if not success:
                print("Could not read a webcam frame.")
                break

            frame = cv2.flip(frame, 1)
            height, width = frame.shape[:2]
            upper_line = height // 3
            lower_line = 2 * height // 3

            # Give the tracker a clean frame before drawing on it.
            rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            image = mp.Image(image_format=mp.ImageFormat.SRGB, data=rgb)
            time_ms = monotonic_ns() // 1_000_000
            result = tracker.detect_for_video(image, time_ms)

            for line in (upper_line, lower_line):
                cv2.line(frame, (0, line), (width - 1, line), (0, 255, 255), 2)

            label = "NO HAND"
            if result.hand_landmarks:
                wrist = result.hand_landmarks[0][0]
                x = int(wrist.x * width)
                y = int(wrist.y * height)
                cv2.circle(frame, (x, y), 10, (0, 255, 0), -1)

                if y < upper_line:
                    label = "HIGH"
                elif y < lower_line:
                    label = "MIDDLE"
                else:
                    label = "LOW"

            if label == "NO HAND" or label == "LOW":
                ready_time = None
            elif label == "MIDDLE" and y >= height * 0.45:
                ready_time = time_ms
            elif label == "HIGH" and ready_time is not None:
                if time_ms - ready_time <= jump_window_ms:
                    jump_count += 1
                    pyautogui.keyUp("down")
                    pyautogui.press("space")
                    print("jump", flush=True)
                ready_time = None

            should_duck = (label == "LOW")
            if should_duck != ducking:
                ducking = should_duck
                if ducking:
                    pyautogui.keyDown("down")
                    print("duck_on", flush=True)
                else:
                    pyautogui.keyUp("down")
                    print("duck_off", flush=True)           
            label = f"{label}   Jumps: {jump_count}"          
            cv2.putText(frame, label, (20, 45), cv2.FONT_HERSHEY_SIMPLEX,
                        1, (0, 255, 0), 2)
            cv2.imshow("DINO wrist tracker", frame)
            if cv2.waitKey(1) & 0xFF == ord("q"):
                break
    finally:
        pyautogui.keyUp("down")
        camera.release()
        cv2.destroyAllWindows()

