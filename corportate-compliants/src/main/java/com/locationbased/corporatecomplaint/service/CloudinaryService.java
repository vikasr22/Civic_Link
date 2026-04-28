package com.locationbased.corporatecomplaint.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.stereotype.Service;

import com.cloudinary.Cloudinary;
import com.locationbased.corporatecomplaint.pojo.CrimeVideos;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

	private final Cloudinary cloudinary;

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public CompletableFuture<List<CrimeVideos>> getCrimeVideoUrls() {
		return CompletableFuture.supplyAsync(() -> {
			List<CrimeVideos> crimeVideosList = new ArrayList<>();

			try {
				Map<String, Object> options = new HashMap<>();
				options.put("resource_type", "video");
				options.put("type", "upload");
				options.put("max_results", 50);
				options.put("tags", true);

				Map result = cloudinary.api().resources(options);
				List<Map> resources = (List<Map>) result.get("resources");

				for (Map resource : resources) {
					String publicId = (String) resource.get("public_id");
					String secureUrl = (String) resource.get("secure_url");
					List<String> tags = (List<String>) resource.get("tags");

					String name = (tags != null && !tags.isEmpty())
							? tags.get(0)
									: publicId;

					if (publicId != null && secureUrl != null) {
						CrimeVideos video = new CrimeVideos(
								name,        // name
								publicId,        // id
								secureUrl        // video URL
								);
						crimeVideosList.add(video);
					}
				}

			} catch (Exception e) {
				throw new RuntimeException("Error fetching videos from Cloudinary", e);
			}

			return crimeVideosList;
		});
	}
}