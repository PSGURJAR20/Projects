import cv2
import numpy as np
import os
import time

# Create necessary directories
os.makedirs('dataset', exist_ok=True)
os.makedirs('trainer', exist_ok=True)

# Initialize face detector
face_cascade = cv2.CascadeClassifier(cv2.data.haarcascades + 'haarcascade_frontalface_default.xml')

def capture_faces():
    """Capture face samples for training"""
    cam = cv2.VideoCapture(0)
    face_id = input("\nEnter numeric user ID (e.g., 1, 2, etc.): ")
    
    print("\n[INFO] Initializing face capture. Look at the camera and wait...")
    count = 0
    
    while True:
        ret, frame = cam.read()
        gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)
        faces = face_cascade.detectMultiScale(gray, 1.3, 5)
        
        for (x, y, w, h) in faces:
            cv2.rectangle(frame, (x, y), (x+w, y+h), (255, 0, 0), 2)
            count += 1
            
            # Save the captured image
            cv2.imwrite(f"dataset/User.{face_id}.{count}.jpg", gray[y:y+h, x:x+w])
            print(f"Saved sample {count}/30")
            
            # Display countdown
            for i in range(3, 0, -1):
                ret, frame = cam.read()
                cv2.putText(frame, f"Next in {i}...", (30, 30), 
                           cv2.FONT_HERSHEY_SIMPLEX, 1, (0, 255, 0), 2)
                cv2.imshow('Capturing Faces', frame)
                cv2.waitKey(500)
        
        cv2.imshow('Capturing Faces', frame)
        
        # Stop after 30 samples or when ESC is pressed
        if cv2.waitKey(100) == 27 or count >= 30:
            break
    
    print("\n[INFO] Finished capturing face samples")
    cam.release()
    cv2.destroyAllWindows()
    return face_id

def train_model():
    """Train the face recognition model"""
    recognizer = cv2.face.LBPHFaceRecognizer_create()
    
    def get_images_and_labels(dataset_path):
        image_paths = [os.path.join(dataset_path, f) for f in os.listdir(dataset_path)]
        face_samples = []
        ids = []
        
        for image_path in image_paths:
            img = cv2.imread(image_path, cv2.IMREAD_GRAYSCALE)
            user_id = int(os.path.split(image_path)[-1].split(".")[1])
            
            faces = face_cascade.detectMultiScale(img)
            for (x, y, w, h) in faces:
                face_samples.append(img[y:y+h, x:x+w])
                ids.append(user_id)
        
        return face_samples, np.array(ids)
    
    print("\n[INFO] Training faces. It will take a few seconds...")
    faces, ids = get_images_and_labels('dataset')
    
    if len(faces) == 0:
        print("[ERROR] No faces found in dataset. Please capture samples first.")
        return False
    
    recognizer.train(faces, ids)
    
    # Save the model
    trainer_path = 'trainer/trainer.yml'
    recognizer.write(trainer_path)
    print(f"\n[INFO] Trained {len(np.unique(ids))} faces")
    return True

def recognize_faces():
    """Recognize faces using the trained model"""
    recognizer = cv2.face.LBPHFaceRecognizer_create()
    trainer_path = 'trainer/trainer.yml'
    
    if not os.path.exists(trainer_path):
        print("[ERROR] Trainer file not found. Please train the model first.")
        return
    
    recognizer.read(trainer_path)
    
    # Names associated with IDs (modify as needed)
    names = {
        1: "Pranshu",
        2: "Sunita",
        3: "Ayush",
        4: "Dakshit",
        # Add more names as needed
    }
    
    cam = cv2.VideoCapture(0)
    font = cv2.FONT_HERSHEY_SIMPLEX
    
    while True:
        ret, frame = cam.read()
        gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)
        faces = face_cascade.detectMultiScale(gray, 1.3, 5)
        
        for (x, y, w, h) in faces:
            cv2.rectangle(frame, (x, y), (x+w, y+h), (255, 0, 0), 2)
            
            id, confidence = recognizer.predict(gray[y:y+h, x:x+w])
            
            if confidence < 100:
                name = names.get(id, f"Unknown ID: {id}")
                confidence_text = f"{name} ({round(100 - confidence)}%)"
                color = (0, 255, 0)
            else:
                confidence_text = "Unknown"
                color = (0, 0, 255)
            
            cv2.putText(frame, confidence_text, (x+5, y-5), font, 1, color, 2)
        
        cv2.imshow('Face Recognition', frame)
        
        if cv2.waitKey(10) == 27:  # ESC key to exit
            break
    
    cam.release()
    cv2.destroyAllWindows()

def main_menu():
    """Display main menu"""
    while True:
        print("\n===== Face Recognition System =====")
        print("1. Capture new face samples")
        print("2. Train model")
        print("3. Recognize faces")
        print("4. Exit")
        
        choice = input("Enter your choice (1-4): ")
        
        if choice == '1':
            capture_faces()
        elif choice == '2':
            if train_model():
                print("[SUCCESS] Model trained successfully!")
            else:
                print("[ERROR] Training failed")
        elif choice == '3':
            recognize_faces()
        elif choice == '4':
            print("Exiting program...")
            break
        else:
            print("Invalid choice. Please try again.")

if __name__ == "__main__":
    main_menu()
