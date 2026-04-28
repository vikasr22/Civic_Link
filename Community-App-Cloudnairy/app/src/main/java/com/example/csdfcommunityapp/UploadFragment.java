package com.example.csdfcommunityapp;


import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;


import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.StorageTask;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;


import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;







public class UploadFragment extends Fragment {
    /*
    The plan is to change the layout in the upload fragment.
    We can't start playing every video the user selects.
    There's also a bug that makes the progress bar goes haywire.....that needs to be sorted

    Edit:
    The progressbar stuff was actually behaving weird due to that video view.....Therefore That is
    sorted out
    I actually fixed the video player bug...no issues now.
    I'm restricting single video upload
    this fragment seems like a green signal from me...no UI for now
     */
    private static final int PICK_VIDEO_REQUEST = 2;
    private Button mButtonChooseVideo;
    private ImageView mPlayPause,mPlayPause1;
    private Button mVideoUpload;
    private VideoView videoView;
    private ListView listView;
    private Uri mVideoURI;
    private ProgressBar mProgressBar;
    private StorageReference mStorageReference;
    private DatabaseReference mDataBaseReference,urlref;
    private StorageTask mUploadTask;
    private TextView textView,textView3;
    private String mfileName;
    private boolean playPAUSE = false;

    FirebaseAuth mFirebaseAuth2;
    List <Upload> mUploads;

    // Required empty public constructor
    public UploadFragment() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_upload, container, false);
        videoView = view.findViewById(R.id.videoView);
        textView3=view.findViewById(R.id.textView3);
        mButtonChooseVideo = view.findViewById(R.id.button);
        mVideoUpload = view.findViewById(R.id.buttonLogIn);
        mProgressBar = view.findViewById(R.id.progressBar);
        mPlayPause = view.findViewById(R.id.button2);
        mPlayPause1 = view.findViewById(R.id.button3);
        mFirebaseAuth2 = FirebaseAuth.getInstance();
        mUploads = new ArrayList<>();
        mfileName = null;
        textView = view.findViewById(R.id.textView);

        String userEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();



        // This is top make separate directories for every user to upload video
        String path = "uploads_"+mFirebaseAuth2.getCurrentUser().getUid();

        mStorageReference = FirebaseStorage.getInstance().getReference(path);

        mDataBaseReference = FirebaseDatabase.getInstance().getReference(path);

//        urlref=FirebaseDatabase.getInstance().getReference("Videos");

        // This button onclick listener helps call the file chooser function to select a video file
        mButtonChooseVideo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFileChooser();
            }
        });




        try {
            MediaManager.init(getContext(),config());
        } catch (Exception e) {
            e.printStackTrace();
        }






        // This button onclick listener helps call the upload function below
        mVideoUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(mVideoURI!=null) {
                    videoView.stopPlayback();
                    mPlayPause.setBackgroundResource(R.drawable.pause);
                    playPAUSE=false;
                    videoView.setVisibility(View.INVISIBLE);
                    uploadFile(userEmail);

                }
                else {
                    Toast.makeText(getActivity(), "No file selected", Toast.LENGTH_SHORT).show();
                }
            }
        });
        mPlayPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(mVideoURI!=null){
                    if(!playPAUSE){
                        videoView.start();
                        mPlayPause1.setVisibility(View.VISIBLE);

                        playPAUSE = true;
                        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                            @Override
                            public void onCompletion(MediaPlayer mp) {
                                mPlayPause1.setVisibility(View.INVISIBLE);

                                playPAUSE=false;
                            }
                        });

                    }else {
                        videoView.pause();
                        mPlayPause1.setVisibility(View.INVISIBLE);

                        playPAUSE=false;

                    }


                }
                else{
                    Toast.makeText(getActivity(),"Choose a file",Toast.LENGTH_SHORT).show();
                }
            }
        });



        return view;
    }

    private Map<String,String> config() {
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", "dcggj3qvy");
        config.put("api_key", "467647135125782");
        config.put("api_secret","oWRktkeHGtGBo9Hgci7aj4Knl0s");
        return config;
    }

    private void uploadFile(String userEmail){
        if (mVideoURI == null) {
            Toast.makeText(getActivity(), "No file selected", Toast.LENGTH_SHORT).show();
            return;
        }


        mProgressBar.setVisibility(View.VISIBLE);
        String filePath = getRealPathFromURI(mVideoURI);



        MediaManager.get().upload(filePath)
                .option("resource_type", "video")
                .option("upload_preset","complaint_upload")
                .option("tags",userEmail)

                
                .callback(new com.cloudinary.android.callback.UploadCallback() {
                              @Override
                              public void onStart(String requestId) {
                                  Toast.makeText(getActivity(), "Upload started...", Toast.LENGTH_SHORT).show();
                              }

                              @Override
                              public void onProgress(String requestId, long bytes, long totalBytes) {
                                  int progress = (int) ((bytes * 100) / totalBytes);
                                  mProgressBar.setProgress(progress);
                              }

                              @Override
                              public void onSuccess(String requestId, Map resultData) {
                                  mProgressBar.setVisibility(View.GONE);

                                  String videoUrl = resultData.get("secure_url").toString();

                                  Log.d("Cloudinary", "Video URL: " + videoUrl);

                                  Toast.makeText(getActivity(), "Upload successful", Toast.LENGTH_LONG).show();

//                                  // Example: Save URL to Firebase Database
//                                  urlref.push().setValue(videoUrl);

                                  textView.setText(videoUrl);


                              }

                              @Override
                              public void onError(String requestId, ErrorInfo error) {
                                  mProgressBar.setVisibility(View.GONE);
                                  Toast.makeText(getActivity(), "Upload Failed: " + error.getDescription(), Toast.LENGTH_LONG).show();


                              }

                              @Override
                              public void onReschedule(String requestId, ErrorInfo error) {
                                  mProgressBar.setVisibility(View.GONE);
                                  Toast.makeText(getActivity(), "Upload Rescheduled", Toast.LENGTH_SHORT).show();
                              }
                          })
                .dispatch();


//        mDataBaseReference.addValueEventListener(new ValueEventListener() {
//                    @Override
//                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
//                            int check = 0;
//                            for (DataSnapshot letsgetsnapshot : dataSnapshot.getChildren()) {
//                                Upload upload = letsgetsnapshot.getValue(com.example.csdfcommunityapp.Upload.class);
//                                mUploads.add(upload);
//                            }
//                            String[] uploadName = new String[mUploads.size()];
//                            for (int j = 0; j < uploadName.length; j++) {
//                                uploadName[j] = mUploads.get(j).getName();
//                                if (mfileName.equals(uploadName[j])) {
//                                    check = 1;
//                                    break;
//                                }
//                            }
//
//                            if (mVideoURI != null) {
//                                if (check == 1) {
//                                    AlertDialog.Builder altdial = new AlertDialog.Builder
//                                            (Objects.requireNonNull(getActivity()));
//                                    altdial.setMessage("You have already uploaded the selected video file(s). " +
//                                            "Do you wish to upload it again? \n(Warning: It will be overwritten " +
//                                            "with the previous file)").setCancelable(false)
//                                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
//                                        @Override
//                                        public void onClick(DialogInterface dialog, int which) {
//                                            dialog.cancel();
//
//                                            final StorageReference fileReference = mStorageReference.child(mfileName);
//                                            mUploadTask = fileReference.putFile(mVideoURI)
//                                                    .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
//                                                        @Override
//                                                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
//                                                            Handler handler = new Handler();
//                                                            handler.postDelayed(new Runnable() {
//                                                                @Override
//                                                                public void run() {
//                                                                    mVideoUpload.setEnabled(true);
//                                                                    mButtonChooseVideo.setEnabled(true);
//                                                                    mPlayPause.setEnabled(true);
//                                                                    textView3.setText("File Name: No file Chosen");
//                                                                    mProgressBar.setProgress(0);
//                                                                }
//                                                            }, 300);
//
//
//                                                            fileReference.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
//                                                                @Override
//                                                                public void onSuccess(Uri uri) {
//                                                                    String videoUrl=uri.toString();
//                                                                    Log.d("Firebase", "Video URL: " + videoUrl);
//
//                                                                    // Retrieve the authenticated user's email
//                                                                    FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
//                                                                    FirebaseUser currentUser = firebaseAuth.getCurrentUser();
//
//                                                                    if (currentUser != null) {
//                                                                        String userEmail = currentUser.getEmail();
//
//                                                                        if (userEmail != null) {
//                                                                            // Replace dots in the email with underscores to use it as a key
//                                                                            String sanitizedEmail = userEmail.replace(".", "_");
//                                                                            // Create a new Upload object
//                                                                            Upload upload = new Upload(mfileName, videoUrl);
//
//
//
//
//
//                                                                            // Store in the database under the user's email
//                                                                            urlref.child(sanitizedEmail)
//                                                                                    .child("name").setValue(mfileName);
//                                                                            urlref.child(sanitizedEmail)
//                                                                                    .child("url").setValue(videoUrl);
//
//                                                                            Log.d("Firebase", "Video data saved under user: " + userEmail);
//                                                                        } else {
//                                                                            Log.e("Firebase", "User email is null");
//                                                                        }
//                                                                    } else {
//                                                                        Log.e("Firebase", "No authenticated user found");
//                                                                    }
//                                                                }
//                                                            }).addOnFailureListener(new OnFailureListener() {
//                                                                @Override
//                                                                public void onFailure(@NonNull Exception e) {
//                                                                    Log.e("Firebase", "Failed to get video URL: " + e.getMessage());
//
//                                                                }
//                                                            });
//
//                                                            Toast.makeText(getActivity(), "Upload successful", Toast.LENGTH_LONG).show();
//                                                            Upload upload = new Upload(mfileName,
//                                                                    Objects.requireNonNull(taskSnapshot.getMetadata()).toString());
//                                                            String uploadId = mDataBaseReference.push().getKey();
//                                                            mDataBaseReference.child(uploadId).setValue(upload);
//
//                                                        }
//                                                    })
//                                                    .addOnFailureListener(new OnFailureListener() {
//                                                        @Override
//                                                        public void onFailure(@NonNull Exception e) {
//                                                            mVideoUpload.setEnabled(true);
//                                                            mButtonChooseVideo.setEnabled(true);
//                                                            textView3.setText("File Name: No file Chosen");
//                                                            mPlayPause.setEnabled(true);
//                                                            Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_SHORT).show();
//                                                        }
//                                                    })
//                                                    .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
//                                                        @Override
//                                                        public void onProgress(@NonNull UploadTask.TaskSnapshot taskSnapshot) {
//
//                                                            mVideoUpload.setEnabled(false);
//                                                            mButtonChooseVideo.setEnabled(false);
//                                                            mPlayPause.setEnabled(false);
//                                                            double progress = (100.0 * taskSnapshot.getBytesTransferred() / taskSnapshot.getTotalByteCount());
//                                                            mProgressBar.setProgress((int) progress);
//                                                        }
//                                                    });
//
//                                            mProgressBar.setProgress(0);
//                                            mVideoURI = null;
//                                            textView3.setText("Uploading: "+mfileName);
//                                        }
//                                    })
//                                            .setNegativeButton("No", new DialogInterface.OnClickListener() {
//                                                @Override
//                                                public void onClick(DialogInterface dialog, int which) {
//                                                    mPlayPause.setBackgroundResource(R.drawable.play);
//                                                    playPAUSE=false;
//                                                    videoView.setVisibility(View.VISIBLE);
//                                                    dialog.cancel();
//                                                }
//                                            });
//                                    AlertDialog alertDialog = altdial.create();
//                                    alertDialog.setTitle("Upload Warning");
//                                    alertDialog.show();
//
//                                } else {
//
//                                    final StorageReference fileReference = mStorageReference.child(mfileName);
//                                    mUploadTask = fileReference.putFile(mVideoURI)
//                                            .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
//                                                @Override
//                                                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
//                                                    Handler handler = new Handler();
//                                                    handler.postDelayed(new Runnable() {
//                                                        @Override
//                                                        public void run() {
//                                                            mVideoUpload.setEnabled(true);
//                                                            mButtonChooseVideo.setEnabled(true);
//                                                            mPlayPause.setEnabled(true);
//                                                            textView3.setText("File Name: No file Chosen");
//                                                            mProgressBar.setProgress(0);
//                                                        }
//                                                    }, 300);
//
//                                                    fileReference.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
//                                                        @Override
//                                                        public void onSuccess(Uri uri) {
//                                                            String videoUrl = uri.toString();
//                                                            Log.d("Firebase", "Video URL: " + videoUrl);
//
//
//                                                            // Retrieve the authenticated user's email
//                                                            FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
//                                                            FirebaseUser currentUser = firebaseAuth.getCurrentUser();
//
//                                                            if (currentUser != null) {
//                                                                String userEmail = currentUser.getEmail();
//
//                                                                if (userEmail != null) {
//                                                                    // Replace dots in the email with underscores to use it as a key
//                                                                    String sanitizedEmail = userEmail.replace(".", "_");
//                                                                    // Create a new Upload object
//                                                                    Upload upload = new Upload(mfileName, videoUrl);
//
//
//                                                                    urlref.child(sanitizedEmail)
//                                                                            .child("name").setValue(mfileName);
//                                                                    urlref.child(sanitizedEmail)
//                                                                            .child("url").setValue(videoUrl);
//
//                                                                    Log.d("Firebase", "Video data saved under user: " + userEmail);
//                                                                } else {
//                                                                    Log.e("Firebase", "User email is null");
//                                                                }
//                                                            } else {
//                                                                Log.e("Firebase", "No authenticated user found");
//                                                            }
//
//                                                        }
//                                                    }).addOnFailureListener(new OnFailureListener() {
//                                                        @Override
//                                                        public void onFailure(@NonNull Exception e) {
//                                                            Log.e("Firebase", "Failed to get video URL: " + e.getMessage());
//
//                                                        }
//                                                    });
//
//                                                    Toast.makeText(getActivity(), "Upload successful", Toast.LENGTH_LONG).show();
//                                                    Upload upload = new Upload(mfileName,
//                                                            Objects.requireNonNull(taskSnapshot.getMetadata()).toString());
//                                                    String uploadId = mDataBaseReference.push().getKey();
//                                                    mDataBaseReference.child(uploadId).setValue(upload);
//
//                                                }
//                                            })
//                                            .addOnFailureListener(new OnFailureListener() {
//                                                @Override
//                                                public void onFailure(@NonNull Exception e) {
//                                                    mVideoUpload.setEnabled(true);
//                                                    mButtonChooseVideo.setEnabled(true);
//                                                    textView3.setText("File Name: No file Chosen");
//                                                    mPlayPause.setEnabled(true);
//                                                    Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_SHORT).show();
//                                                }
//                                            })
//                                            .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
//                                                @Override
//                                                public void onProgress(@NonNull UploadTask.TaskSnapshot taskSnapshot) {
//
//                                                    mVideoUpload.setEnabled(false);
//                                                    mButtonChooseVideo.setEnabled(false);
//                                                    mPlayPause.setEnabled(false);
//                                                    double progress = (100.0 * taskSnapshot.getBytesTransferred() / taskSnapshot.getTotalByteCount());
//                                                    mProgressBar.setProgress((int) progress);
//                                                }
//                                            });
//
//                                    mProgressBar.setProgress(0);
//                                    mVideoURI = null;
//                                    textView3.setText("Uploading: "+mfileName);
//
//                            }
//                        }
//                    }
//
//                    @Override
//                    public void onCancelled(@NonNull DatabaseError databaseError) {
//                        Log.i("failed to read value ", databaseError.toException().toString());
//                    }
//                });

    }

    private String getRealPathFromURI(Uri uri) {
        String[] proj = { MediaStore.Video.Media.DATA };
        Cursor cursor = getActivity().getContentResolver().query(uri, proj, null, null, null);
        if (cursor != null) {
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA);
            cursor.moveToFirst();
            String path = cursor.getString(column_index);
            cursor.close();
            return path;
        }


        return null;
    }

    // The intent Type is specifically set to mp4 to only allow mp4 video types, might wanna change later
    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("video/mp4");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_VIDEO_REQUEST);


    }

    @SuppressLint("Range")
    public String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            Cursor cursor = getActivity().getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    result = cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME));
                }
            } finally {
                cursor.close();
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }


    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == PICK_VIDEO_REQUEST && resultCode==getActivity().RESULT_OK
                && data!=null && data.getData()!=null) {
            mVideoURI = data.getData();
            mfileName = getFileName(mVideoURI);
            String temp = "File Name: "+mfileName;
            textView3.setText(temp);
            videoView.setVideoURI(mVideoURI);
            videoView.setVisibility(View.VISIBLE);



        }
    }

}
