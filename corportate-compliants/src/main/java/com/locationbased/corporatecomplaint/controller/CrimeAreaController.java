package com.locationbased.corporatecomplaint.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.locationbased.corporatecomplaint.constant.EndPoints;
import com.locationbased.corporatecomplaint.pojo.CrimeComplaints;
import com.locationbased.corporatecomplaint.pojo.CrimeLocation;
import com.locationbased.corporatecomplaint.pojo.CrimeVideos;
import com.locationbased.corporatecomplaint.service.CloudinaryService;
import com.locationbased.corporatecomplaint.service.EmailService;
import com.locationbased.corporatecomplaint.service.FirebaseService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping(EndPoints.CRIME_MAPPING)
public class CrimeAreaController {
	
	private final EmailService emailService;
	private final FirebaseService firebaseService;
	private final CloudinaryService cloudinaryService;

	// police login page
	@GetMapping({ EndPoints.EMPTY_SLASH, EndPoints.POLICE_LOGIN })
	public String showPoliceLogin() {
		log.info("police login page invoked.");

		return EndPoints.POLICE_LOGIN_PAGE;
	}

	// home page
	@GetMapping(EndPoints.HOME)
	public String showIndex() {
		log.info("home page invoked.");

		return EndPoints.INDEX_PAGE;
	}
	
	// About Us page
	@GetMapping(EndPoints.ABOUT)
	public String showAboutUs() {
		log.info("About Us page invoked.");

		return EndPoints.ABOUT_PAGE;
	}

	// map page
	@GetMapping(EndPoints.MAP_AREAS)
	public String showMap() {
		log.info("map page invoked.");

		return EndPoints.MAP_PAGE;
	}

	@ResponseBody
	@PostMapping(EndPoints.POLICE_LOGIN)
	public ResponseEntity<Map<String, String>> loginUser(
			@RequestBody Map<String, String> request) {
		log.info("police login post method invoked");

		log.info("request: " + request);

		String idToken = request.get("token");
		Map<String, String> response = new HashMap<>();

		try {
			// Verify the ID token
			FirebaseToken decodedToken = FirebaseAuth
					.getInstance().verifyIdToken(idToken);
			String uid = decodedToken.getUid();
			String email = decodedToken.getEmail();

			log.info("uid: " + uid + " email: " + email);

			// If verification is successful
			response.put("status", "success");
			response.put("message", "Login successful!");
			return ResponseEntity.ok(response);
		} catch (FirebaseAuthException e) {
			log.error("User already exist");
			// If verification fails
			response.put("status", "error");
			response.put("message", "Invalid token. Login failed.");
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
		}
	}

	// crime locations page
	@GetMapping(EndPoints.CRIME_LOCATIONS)
	public String showCrimeLocation(Model model) {
		log.info("crime complaint page invoked.");
		// Fetch the list of crimeLocations
		CompletableFuture<List<CrimeLocation>> crimeLocationsListFuture = 
				firebaseService.getAllCrimeLocations();

		try {
			List<CrimeLocation> crimeLocations = crimeLocationsListFuture.get();
			log.info("Fetched crime locations: " + crimeLocations);
			model.addAttribute("crimeLocations", crimeLocations);
		} catch (Exception e) {
			log.error("Error fetching crimeLocations: {}", e.getMessage());
			model.addAttribute("crimeLocations", Collections.emptyList());
		}

		return EndPoints.COMPLAINTS_CRIME_LOCATION_DETAILS_PAGE;
	}

	// unresolved complaint page
	@GetMapping(EndPoints.CRIME_COMPLAINTS)
	public String showCrimeComplaints(Model model) {
		log.info("crime complaints page invoked.");
		CompletableFuture<List<CrimeComplaints>> crimeComplaintsListFuture = 
				firebaseService.getAllCrimeComplaints();

		try {
			List<CrimeComplaints> crimeComplaints = 
					crimeComplaintsListFuture.get();
			log.info("Fetched crime complaints: {}", crimeComplaints);
			model.addAttribute("crimeComplaints", crimeComplaints);
		} catch (Exception e) {
			log.error("Error fetching crime complaints: {}", e.getMessage(), e);
			model.addAttribute("crimeComplaints", Collections.emptyList());
		}

		return EndPoints.COMPLAINTS_UNRESOLVED_COMPLAINT_PAGE;
	}

	// send accept complaint mail
	@GetMapping(EndPoints.ACCEPT_COMPLAINT_MAIL)
	public ResponseEntity<String> acceptComplaintMail(
			@RequestParam String email, 
			@RequestParam String name) {
		log.info("Received complaint for: " + name + " (" + email + ")");

		// Send confirmation email
		emailService.sendComplaintConfirmation(email,
				name);

		return ResponseEntity.ok("Complaint processed successfully for " 
				+ name + ".");
	}
	
	// send reject complaint logic
	@GetMapping(EndPoints.REJECT_COMPLAINT_MAIL)
	public ResponseEntity<String> rejectComplaintMail(
	        @RequestParam String email,
	        @RequestParam String name) {

	    log.info("Complaint rejected for: " + name + " (" + email + ")");

	    emailService.sendComplaintRejection(email, name);

	    return ResponseEntity.ok("Complaint rejected for " + name + ".");
	}

	// get all crime details
	@ResponseBody
	@GetMapping(EndPoints.GET_ALLCRIME)
	public CompletableFuture<List<CrimeLocation>> getCrimeLocations() {
		return firebaseService.getAllCrimeLocations();
	}

	// under investigation complaints page
	@GetMapping(EndPoints.CRIME_INVESTIGATION)
	public String showCrimeInvestigation(Model model) {
		log.info("crime investigation page invoked.");
		CompletableFuture<List<CrimeComplaints>> underInvestigationListFuture = 
				firebaseService.getAllUnderInvestigationDetails();

		try {
			List<CrimeComplaints> underInvestigation = 
					underInvestigationListFuture.get();
			log.info("Fetched complaints underInvestigation: {}",
					underInvestigation);
			model.addAttribute("underInvestigation", underInvestigation);
		} catch (Exception e) {
			log.error("Error fetching complaints underInvestigation: {}",
					e.getMessage(), e);
			model.addAttribute("underInvestigation", Collections.emptyList());
		}

		return EndPoints.COMPLAINTS_UNDER_INVESTIGATION_PAGE;
	}

	// send closed complaint mail
	@GetMapping(EndPoints.CLOSED_COMPLAINT_MAIL)
	public ResponseEntity<String> closedComplaintMail(
			@RequestParam String email,
			@RequestParam String name) {
		log.info("Received complaint for: " + name + " (" + email + ")");

		// Send confirmation email
		emailService.sendComplaintClosed(email,
				name);

		return ResponseEntity.ok("Complaint processed successfully for " 
				+ name + ".");
	}

	// resolved complaints page
	@GetMapping(EndPoints.RESOLVED_CRIMES)
	public String showResolvedCrimes(Model model) {
		log.info("crime resolved page invoked.");
		CompletableFuture<List<CrimeComplaints>> complaintClosedListFuture = 
				firebaseService.getAllResolvedCrimes();

		try {
			List<CrimeComplaints> complaintClosed = 
					complaintClosedListFuture.get();
			log.info("Fetched complaintClosed: {}", complaintClosed);
			model.addAttribute("complaintClosed", complaintClosed);
		} catch (Exception e) {
			log.error("Error fetching complaintClosed: {}", e.getMessage(), e);
			model.addAttribute("complaintClosed", Collections.emptyList());
		}

		return EndPoints.COMPLAINTS_RESOLVED_COMPLAINTS_PAGE;
	}
	
	@GetMapping(EndPoints.CRIME_VIDEOS)
	public String getCrimeVideos(Model model) {
	    log.info("crime videos page invoked.");

	    CompletableFuture<List<CrimeVideos>> videosFuture =
	            cloudinaryService.getCrimeVideoUrls();

	    try {
	        List<CrimeVideos> crimeVideosList = videosFuture.get();
	        log.info("Fetched crimeVideosList: {}", crimeVideosList);
	        model.addAttribute("videos", crimeVideosList);
	    } catch (Exception e) {
	        log.error("Error fetching crimeVideosList", e);
	        model.addAttribute("videos", Collections.emptyList());
	    }

	    return EndPoints.CRIME_VIDEOS_PAGE;
	}

}