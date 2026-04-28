package com.locationbased.corporatecomplaint.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.stereotype.Service;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.locationbased.corporatecomplaint.pojo.CrimeComplaints;
import com.locationbased.corporatecomplaint.pojo.CrimeLocation;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class FirebaseService {
	// get all the crime locations
	public CompletableFuture<List<CrimeLocation>> getAllCrimeLocations() {
		FirebaseDatabase database = FirebaseDatabase.getInstance();
		DatabaseReference ref = database.getReference("Location_Status");

		CompletableFuture<List<CrimeLocation>> future = 
				new CompletableFuture<>();

		ref.addListenerForSingleValueEvent(new ValueEventListener() {
			@Override
			public void onDataChange(DataSnapshot snapshot) {
				if (snapshot.exists()) {
					List<CrimeLocation> locations = new ArrayList<>();
					for (DataSnapshot child : snapshot.getChildren()) {
						CrimeLocation loc = child.getValue(CrimeLocation.class);
						if (loc != null) {
							locations.add(loc);
						}
					}
					future.complete(locations);
				} else {
					future.complete(Collections.emptyList());
				}
			}

			@Override
			public void onCancelled(DatabaseError error) {
				future.completeExceptionally(new RuntimeException(
						"Database access error: " + error.getMessage()));
			}
		});

		return future;
	}

	// Get all crime complaints with status "Complaint Registered"
	public CompletableFuture<List<CrimeComplaints>> getAllCrimeComplaints() {
		FirebaseDatabase database = FirebaseDatabase.getInstance();
		DatabaseReference ref = database.getReference("Complaints");

		CompletableFuture<List<CrimeComplaints>> future = 
				new CompletableFuture<>();

		ref.addListenerForSingleValueEvent(new ValueEventListener() {
			@Override
			public void onDataChange(DataSnapshot snapshot) {
				try {
					if (snapshot.exists()) {
						List<CrimeComplaints> complaints = new ArrayList<>();
						for (DataSnapshot child : snapshot.getChildren()) {
							CrimeComplaints complaint = 
									child.getValue(CrimeComplaints.class);
							if (complaint != null && "Complaint Registered"
									.equals(complaint.getStatus())) {
								complaints.add(complaint);
							}
						}
						log.info("Fetched complaints with status "
								+ "'Complaint Registered': {}", complaints);
						future.complete(complaints);
					} else {
						log.warn("No complaints found in the database.");
						future.complete(Collections.emptyList());
					}
				} catch (Exception e) {
					log.error("Error parsing complaints data: {}", 
							e.getMessage(), e);
					future.completeExceptionally(e);
				}
			}

			@Override
			public void onCancelled(DatabaseError error) {
				log.error("Database access error: {}", error.getMessage());
				future.completeExceptionally(new RuntimeException(
						"Database error: " + error.getMessage()));
			}
		});

		return future;
	}

	// get all under investigation details
	public CompletableFuture<List<CrimeComplaints>>
	getAllUnderInvestigationDetails() {
		FirebaseDatabase database = FirebaseDatabase.getInstance();
		DatabaseReference ref = database.getReference("Complaints");

		CompletableFuture<List<CrimeComplaints>> future = 
				new CompletableFuture<>();

		ref.addListenerForSingleValueEvent(new ValueEventListener() {
			@Override
			public void onDataChange(DataSnapshot snapshot) {
				try {
					if (snapshot.exists()) {
						List<CrimeComplaints> complaints = new ArrayList<>();
						for (DataSnapshot child : snapshot.getChildren()) {
							CrimeComplaints complaint = child.getValue(
									CrimeComplaints.class);
							if (complaint != null && "Under Investigation"
									.equals(complaint.getStatus())) {
								complaints.add(complaint);
							}
						}
						log.info("Fetched complaints with status "
								+ "'Under Investigation': {}", complaints);
						future.complete(complaints);
					} else {
						log.warn("No complaints found in the database.");
						future.complete(Collections.emptyList());
					}
				} catch (Exception e) {
					log.error("Error parsing complaints data: {}",
							e.getMessage(), e);
					future.completeExceptionally(e);
				}
			}

			@Override
			public void onCancelled(DatabaseError error) {
				log.error("Database access error: {}", error.getMessage());
				future.completeExceptionally(new RuntimeException(
						"Database error: " + error.getMessage()));
			}
		});

		return future;
	}

	// get all resolved crimes details
	public CompletableFuture<List<CrimeComplaints>> getAllResolvedCrimes() {
		FirebaseDatabase database = FirebaseDatabase.getInstance();
		DatabaseReference ref = database.getReference("Complaints");

		CompletableFuture<List<CrimeComplaints>> future = 
				new CompletableFuture<>();

		ref.addListenerForSingleValueEvent(new ValueEventListener() {
			@Override
			public void onDataChange(DataSnapshot snapshot) {
				try {
					if (snapshot.exists()) {
						List<CrimeComplaints> complaints = new ArrayList<>();
						for (DataSnapshot child : snapshot.getChildren()) {
							CrimeComplaints complaint = child.getValue(
									CrimeComplaints.class);
							if (complaint != null && "Closed Complaint"
									.equals(complaint.getStatus())) {
								complaints.add(complaint);
							}
						}
						log.info("Fetched complaints with status "
								+ "'Closed Complaint': {}", complaints);
						future.complete(complaints);
					} else {
						log.warn("No complaints found in the database.");
						future.complete(Collections.emptyList());
					}
				} catch (Exception e) {
					log.error("Error parsing complaints data: {}",
							e.getMessage(), e);
					future.completeExceptionally(e);
				}
			}

			@Override
			public void onCancelled(DatabaseError error) {
				log.error("Database access error: {}", error.getMessage());
				future.completeExceptionally(new RuntimeException(
						"Database error: " + error.getMessage()));
			}
		});

		return future;
	}
	 
}