package edu.esp.picturefilter;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.exifinterface.media.ExifInterface;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PointF;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceContour;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import com.google.mlkit.vision.face.FaceLandmark;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@SuppressLint("SetTextI18n")
public class MainActivity extends AppCompatActivity {

    final static String TAG = "MainActivity";  //for logger.
    //widgets
    ImageView iv;
    TextView logger;

    //for taking pictures.
    String imagefile;
    Uri mediaURI;  //for the sdcard code.
    ActivityResultLauncher<Intent> ActivityResultlocal, ActivityResultSD;

    //drawing and mlkit.
    Bitmap imagebmp;

    Paint myPaint;
 Bitmap diamondBMP, diamondScaleBMP;
Bitmap monocleBMP, monocleScaleBMP;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        //place picture here
        iv = findViewById(R.id.imageView);
        logger = findViewById(R.id.logger);

        //THIS is for take pictures that go into the local app directory.
        ActivityResultlocal = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {

            @Override
            public void onActivityResult(ActivityResult result) {

                if (result.getResultCode() == Activity.RESULT_OK) {
                    //Intent data = result.getData();  //since we provided a filename, it will come back null.  don't use.
                    imagebmp = loadAndRotateImage(imagefile);  //we need the bitmap image in processor.
                    iv.setImageBitmap(imagebmp);
                    logger.setText("File has been successfully loaded.");
                } else {
                    logger.setText("File load has failed.");
                    Toast.makeText(getApplicationContext(), "Request was canceled.", Toast.LENGTH_SHORT).show();
                    imagebmp = null;
                }
            }
        });

        //take a picture and have it stored in our local space.  with need providers so the camera can access our space.
        findViewById(R.id.takepicture).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
                File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
                File mediaFile = new File(storageDir.getPath() + File.separator + "IMG_" + timeStamp + ".jpg");
                Uri photoURI = FileProvider.getUriForFile(getApplicationContext(),
                    "edu.esp.picturefilter.fileprovider",
                    mediaFile);

                imagefile = mediaFile.getAbsolutePath();  //we need to store value to use on the return.
                Log.wtf("File", imagefile);

                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                ActivityResultlocal.launch(intent);
            }
        });


        findViewById(R.id.process).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processorLandmark();
                processorContour();
            }
        });

        //load up an image.
        diamondBMP = BitmapFactory.decodeResource(getResources(), R.drawable.diamond);

        //This code will scale the image down to %30 of it's size.
        diamondScaleBMP = Bitmap.createScaledBitmap(diamondBMP, (int) (diamondBMP.getWidth() * 0.99), (int) (diamondBMP.getHeight() * 0.99), true);

        //Example for Paint object
        myPaint = new Paint();
        myPaint.setColor(Color.rgb(12, 38, 206));  //is a blue color
        myPaint.setAlpha(120);
        myPaint.setStyle(Paint.Style.FILL); //filled in rectangles.

    }

    /**
     * This is the facedector code that will process and image and then you can draw on the image.
     */

    public void processorLandmark() {
        if (imagebmp == null) return;
        InputImage image = InputImage.fromBitmap(imagebmp, 0);
        //now setup the face detector and process the image.
        // High-accuracy landmark detection and face classification
        FaceDetectorOptions highAccuracyOpts =
            new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)  //MODE_FAST
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL) //eyes, ears, nose, cheeks, mouth, etc.
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)  //smiling and eyes open
                .build();
        //FaceDetector detector = FaceDetection.getClient(highAccuracyOpts);
        FaceDetector detector = FaceDetection.getClient(highAccuracyOpts);
        Task<List<Face>> result =
            detector.process(image)
                .addOnSuccessListener(
                    new OnSuccessListener<List<Face>>() {
                        @Override
                        public void onSuccess(List<Face> faces) {
                            // Task completed successfully
                            if (faces == null) {
                                logger.setText("No face feature were found.");
                            }
                            drawOnImageLandmark(faces);
                        }
                    })
                .addOnFailureListener(
                    new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            // Task failed with an exception
                            logger.setText("Processor failed!");
                            e.printStackTrace();  //see logcat for failure.
                        }
                    });


    }

    public void processorContour() {
        if (imagebmp == null) return;
        InputImage image = InputImage.fromBitmap(imagebmp, 0);
        //now setup the face detector and process the image.
        //Real-time contour detection (not can't do landmark with contour)
        FaceDetectorOptions realTimeOpts =
            new FaceDetectorOptions.Builder()
                .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
                .build();
        FaceDetector detector = FaceDetection.getClient(realTimeOpts);
        Task<List<Face>> result =
            detector.process(image)
                .addOnSuccessListener(
                    new OnSuccessListener<List<Face>>() {
                        @Override
                        public void onSuccess(List<Face> faces) {
                            // Task completed successfully
                            if (faces == null) {
                                logger.setText("No face feature were found.");
                            }
                            drawOnImageContour(faces);
                        }
                    })
                .addOnFailureListener(
                    new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            // Task failed with an exception
                            logger.setText("Processor failed!");
                            e.printStackTrace();  //see logcat for failure.
                        }
                    });


    }

    /**
     * Use this method to draw on the picture
     */


    void drawOnImageLandmark(List<Face> faces) {
        //in order to call here, the imagebmp should exist, but checking anyway.
        if (imagebmp == null) return;
        Canvas canvas = new Canvas(imagebmp);
        // https://developers.google.com/android/reference/com/google/mlkit/vision/face/Face  for all the options
        //https://developers.google.com/ml-kit/vision/face-detection/face-detection-concepts for differences.
        //For landmarks use this code constants.
        /* FaceLandmark.MOUTH_BOTTOM,
            FaceLandmark.MOUTH_RIGHT,
            FaceLandmark.MOUTH_LEFT,
            FaceLandmark.RIGHT_EYE,
            FaceLandmark.LEFT_EYE,
            FaceLandmark.RIGHT_EAR,
            FaceLandmark.LEFT_EAR,
            FaceLandmark.RIGHT_CHEEK,
            FaceLandmark.LEFT_CHEEK,
            FaceLandmark.NOSE_BASE
         */
        Paint GreenPaint = new Paint();
        GreenPaint.setColor(Color.GREEN);
        GreenPaint.setStyle(Paint.Style.STROKE);
        GreenPaint.setStrokeWidth(5.0f);
        monocleBMP = BitmapFactory.decodeResource(getResources(), R.drawable.monocle);
        for (Face face : faces) {  //remember the can be more then one face in the picture.
            FaceLandmark leftEye = face.getLandmark(FaceLandmark.LEFT_EYE);
            if (leftEye != null && leftEye.getPosition() != null) {
                if (face.getLeftEyeOpenProbability() != null) {
                    if (face.getLeftEyeOpenProbability() > .75) {  //open, so show circle
                        canvas.drawBitmap(monocleBMP, leftEye.getPosition().x - 64, leftEye.getPosition().y - 64, myPaint);
                    }
                }
            }
            //draw a duck on the left ear.
            FaceLandmark leftEar = face.getLandmark(FaceLandmark.LEFT_EAR);
            if (leftEar != null) { //found on left ear
                canvas.drawBitmap(diamondBMP, leftEar.getPosition().x - 64, leftEar.getPosition().y - 64, myPaint);
            }

            //draw a rectangle around the mouth
            FaceLandmark leftmouth = face.getLandmark(FaceLandmark.MOUTH_LEFT);
            FaceLandmark rightmouth = face.getLandmark(FaceLandmark.MOUTH_RIGHT);
            FaceLandmark bottommouth = face.getLandmark(FaceLandmark.MOUTH_BOTTOM);
            float lx, ly, rx, ry, mx, my;
            if (leftmouth != null && rightmouth != null && bottommouth != null) {
                //     Log.d(TAG, "LEFT MOUTH");
                lx = leftmouth.getPosition().x;
                ly = leftmouth.getPosition().y;

                //      Log.d(TAG, "RIGHT MOUTH");
                rx = rightmouth.getPosition().x;
                ry = rightmouth.getPosition().y;

                //      Log.d(TAG, "BOTTOM MOUTH");
                mx = bottommouth.getPosition().x;
                my = bottommouth.getPosition().y;

                //now draw the mouth.   First check if all points exists
                if (lx > 0.0f && rx > 0.0f && mx > 0.0f) {
                    //so first if one side of the mouth is higher, use that one.
                    if (ly < ry)  //left side is higher
                        ry = ly;
                    else
                        ly = ry;
                    //okay, the points exist, so lets draw
                    canvas.drawRect(lx, ly, rx, my, myPaint);
                }
            }
        }

        //and lastly update the imageView.
        iv.setImageBitmap(imagebmp);
        iv.invalidate();
    }

    /**
     * Use this method to draw on the picture
     */
    void drawOnImageContour(List<Face> faces) {
        //in order to call here, the imagebmp should exist, but checking anyway.
        if (imagebmp == null) return;
        Canvas canvas = new Canvas(imagebmp);
        Paint GreenPaint = new Paint();
        GreenPaint.setColor(Color.GREEN);
        GreenPaint.setStyle(Paint.Style.FILL);
        GreenPaint.setStrokeWidth(5.0f);
        //https://developers.google.com/ml-kit/vision/face-detection/face-detection-concepts for differences.
        // getAllContours if using contours options
        /* FaceContour.FACE
        FaceContour.LEFT_CHEEK
        FaceContour.LEFT_EYE
        FaceContour.LEFT_EYEBROW_BOTTOM
        FaceContour.LEFT_EYEBROW_TOP
        FaceContour.LOWER_LIP_BOTTOM
        FaceContour.LOWER_LIP_TOP
        FaceContour.NOSE_BOTTOM
        FaceContour.NOSE_BRIDGE
        FaceContour.RIGHT_CHEEK
        FaceContour.RIGHT_EYE
        FaceContour.RIGHT_EYEBROW_BOTTOM
        FaceContour.RIGHT_EYEBROW_TOP
        FaceContour.UPPER_LIP_BOTTOM
        FaceContour.UPPER_LIP_TOP
         */
        for (Face face : faces) {  //remember the can be more then one face in the picture.
            List<PointF> points = face.getContour(FaceContour.RIGHT_EYE).getPoints();
            for (PointF point : points) {
                canvas.drawCircle(point.x, point.y, 5, GreenPaint);
            }
        }

        //and lastly update the imageView.
        iv.setImageBitmap(imagebmp);
        iv.invalidate();
    }


    /**
     * loads and rotates a file as needed, based on the orientation found in the file
     */

    public Bitmap loadAndRotateImage(String path) {
        int rotate = 0;
        ExifInterface exif;

        Bitmap bitmap = BitmapFactory.decodeFile(path);
        try {
            exif = new ExifInterface(path);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL);
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_270:
                rotate = 270;
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                rotate = 180;
                break;
            case ExifInterface.ORIENTATION_ROTATE_90:
                rotate = 90;
                break;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(rotate);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(),
            bitmap.getHeight(), matrix, true);
    }


}