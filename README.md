# DINO — Wrist-Controlled Dinosaur Game

A dinosaur runner built by **[Sreejitha (@sreejithanitturu)](https://github.com/sreejithanitturu)** and **[Abigail (@abigail7030)](https://github.com/abigail7030)**. Play using your keyboard or control the dinosaur with your wrist through a webcam.


The game runs in Java Swing. A Python computer-vision script tracks your wrist with MediaPipe, detects jump and duck gestures, and sends keyboard input to the game using PyAutoGUI.

## What we built

- A dinosaur runner with cacti, flying birds, collision detection, and three lives.
- Webcam controls that turn wrist movements into jumping and ducking.
- A camera preview showing wrist position, movement zones, and a gesture jump counter.
- Slower obstacle movement, longer jumps, and wider obstacle spacing for gesture-based play.
- A 60-second cactus-only warm-up at the start of each run, including after continuing from a lost life. Birds can spawn after the warm-up.
- Menu, score, lost-life, game-over, and replay screens with embedded artwork.
- Last-game and session-best scores, plus an overall best score saved locally using Java Preferences.

## How the controls work

The camera view is divided into three horizontal zones based on your wrist position.

| Action | Keyboard | Wrist gesture |
| --- | --- | --- |
| Jump | Space | Move from the lower part of MIDDLE into HIGH within 0.9 seconds |
| Duck | Hold the Down arrow | Hold your wrist in LOW |
| Stand | Release the Down arrow | Move your wrist out of LOW |
| Continue or restart | R on the lost-life or replay screen | Use the game buttons or keyboard |

For a jump, begin with your wrist near the bottom of the middle zone. Keeping your hand in HIGH produces one jump per qualifying movement. Return to MIDDLE before the next jump.

**Keep the game window focused while playing.** PyAutoGUI sends input to whichever application is selected. Arrange the camera preview beside the game, then click the game window.

The preview's **Jumps** counter counts detected gestures. The game's **score** counts obstacles passed, including each cactus in a pair.

## Requirements

- Java JDK 21, including the `javac` compiler
- Python 3.11
- Conda for the setup instructions below
- A webcam
- A desktop session with access to the camera and keyboard input

The setup used during development was macOS with Conda and Python 3.11. The latest merged Java version still needs an end-to-end gameplay check. Windows and Linux support has not been verified.

## Project structure

```text
DINO/
├── DinoGame.java
└── cv/
    ├── camera.py
    ├── gestures.py
    ├── wrist_tracker.py
    ├── requirements.txt
    └── models/
        └── hand_landmarker.task
```

`DinoGame.java` contains the game classes and embedded artwork. `cv/gestures.py` is the entry point for wrist-controlled play. The model file must remain inside `cv/models/`.

## Setup

### 1. Get the project

Clone the repository using an account with access:

```bash
git clone https://github.com/sreejithanitturu/DINO.git
cd DINO
```

Alternatively, use GitHub's **Code → Download ZIP**, extract it, and open Terminal in the extracted folder. If it is in your Mac's Documents folder:

```bash
cd ~/Documents/DINO-main
```

### 2. Check Java

```bash
java -version
javac -version
```

If either command cannot find Java, install JDK 21 and reopen Terminal before continuing.

### 3. Create the Python environment

From the project folder:

```bash
conda create -n dino-cv python=3.11 -y
conda activate dino-cv
python -m pip install -r cv/requirements.txt
```

The dependency file includes MediaPipe, NumPy, OpenCV, and PyAutoGUI.

### 4. Allow access on macOS

- Allow camera access when prompted. You can review it under **System Settings → Privacy & Security → Camera**.
- Enable **Terminal** under **System Settings → Privacy & Security → Accessibility** so the Python script can send keyboard input.
- If a permission change does not take effect, quit and reopen Terminal, then activate the environment again.

## Run the game

### Terminal 1 — Java game

From the project folder:

```bash
javac DinoGame.java
java DinoGame
```

You can play with Space and the Down arrow immediately.

### Terminal 2 — Wrist controls

Open another terminal tab, navigate to the same project folder, then run:

```bash
conda activate dino-cv
cd cv
python gestures.py
```

Keep both programs running. Position the camera preview beside the game, click the game window, and select **Start**.

Move your wrist from lower MIDDLE to HIGH to jump over cacti. Hold it in LOW to duck under birds. Start the jump while there is still a gap before the cactus.

To stop the camera, click its preview and press **Q**, or press **Control + C** in its terminal. Close the Java window to exit the game.

## Troubleshooting

| Problem | What to check |
| --- | --- |
| Java runtime or compiler cannot be found | Install a JDK and check both `java -version` and `javac -version`. |
| `ModuleNotFoundError` for `cv2`, `mediapipe`, or `pyautogui` | Activate `dino-cv`, then install `cv/requirements.txt` from the project folder. |
| Model file cannot be found | Check that `cv/models/hand_landmarker.task` exists. |
| Camera will not open | Check camera permission and close other applications using the webcam. |
| Gestures register but the Dino does not move | Click the game window, check Terminal's Accessibility permission, and verify that the game is currently playing. |
| Jump gesture does not register | Start in the lower part of MIDDLE and reach HIGH within 0.9 seconds. Keep your wrist visible. |
| The Dino hits a cactus while rising | Begin the jump slightly earlier. |
| `KeyboardInterrupt` appears after Control + C | This is the expected result of stopping the camera script manually. |

## Built together

This project combines Java game development with Python computer vision and gesture input. Both contributors worked together to bring the game and camera controls into a playable project.

- **Sreejitha — [@sreejithanitturu](https://github.com/sreejithanitturu)**
- **Abigail - [@abigail7030](https://github.com/abigail7030)**
