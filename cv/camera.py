import cv2

camera = cv2.VideoCapture(0)

if not camera.isOpened():
    raise SystemExit("Could not open the webcam. Check camera permissions.")

try:
    while True:
        success, frame = camera.read()
        if not success:
            print("Could not read a frame.")
            break

        frame = cv2.flip(frame, 1)
        height, width = frame.shape[:2]

        # Two lines divide the preview into high, middle, and low zones.
        for y in (height // 3, 2 * height // 3):
            cv2.line(frame, (0, y), (width - 1, y), (0, 255, 255), 2)

        cv2.imshow("DINO webcam", frame)
        if cv2.waitKey(1) & 0xFF == ord("q"):
            break
finally:
    camera.release()
    cv2.destroyAllWindows()
