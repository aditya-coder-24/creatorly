package com.creatorly.config;

import com.creatorly.entity.*;
import com.creatorly.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Seeds 16 fictional Indian creator profiles, niches, collaboration requests,
 * messages, notifications, and feed posts for academic demonstration.
 * Demo login for all seeded accounts: password = "Creator@123"
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Value("${creatorly.seed.enabled:true}")
    private boolean seedEnabled;

    private final UserRepository userRepo;
    private final CreatorProfileRepository profileRepo;
    private final NicheRepository nicheRepo;
    private final UserInterestRepository interestRepo;
    private final CollaborationRequestRepository collabRepo;
    private final MessageRepository messageRepo;
    private final NotificationRepository notifRepo;
    private final CreatorPostRepository postRepo;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepo, CreatorProfileRepository profileRepo,
                      NicheRepository nicheRepo, UserInterestRepository interestRepo,
                      CollaborationRequestRepository collabRepo, MessageRepository messageRepo,
                      NotificationRepository notifRepo, CreatorPostRepository postRepo,
                      PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.profileRepo = profileRepo;
        this.nicheRepo = nicheRepo;
        this.interestRepo = interestRepo;
        this.collabRepo = collabRepo;
        this.messageRepo = messageRepo;
        this.notifRepo = notifRepo;
        this.postRepo = postRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled || userRepo.count() > 0) return;

        seedNiches();
        String encodedPw = passwordEncoder.encode("Creator@123");

        User u1 = createCreator("Aarav Mehta", "aarav.creates", "aarav@creatorly.in", encodedPw,
                "Visual storyteller & travel filmmaker capturing hidden corners of India. Open to reels & brand shoots.",
                "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=300&h=300&fit=crop",
                "Mumbai", "Travel", "Photography", "aarav.creates", 48500, 142, 310,
                "Reels, Short Videos", "Reels Collab, Travel Vlogs, Brand Shoots", "Mumbai / Pan India", "Gen Z & Young Adults", 412, true,
                List.of("Reels Collab", "Travel Vlogs", "Brand Shoots", "Cinematic Edits"));

        User u2 = createCreator("Ananya Sharma", "ananya.styles", "ananya@creatorly.in", encodedPw,
                "Minimalist fashion, Indo-western styling & everyday lifestyle diaries from Mumbai.",
                "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=300&h=300&fit=crop",
                "Mumbai", "Fashion", "Lifestyle", "ananya.styles", 52000, 215, 420,
                "Reels, Photography", "Lookbooks, Reels Collab, Brand Shoots", "Mumbai", "Gen Z & Young Adults", 530, true,
                List.of("Reels Collab", "Lookbooks", "Brand Shoots", "Styling"));

        User u3 = createCreator("Rohan Verma", "rohan.techlab", "rohan@creatorly.in", encodedPw,
                "Unbiased gadget reviews, budget setups & coding productivity tips from Bengaluru.",
                "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=300&h=300&fit=crop",
                "Bengaluru", "Technology", "Education", "rohan.techlab", 64000, 189, 240,
                "Reviews, Tutorials", "Tech Reviews, Podcasts, YouTube Collabs", "Bengaluru / Remote", "Tech Enthusiasts", 498, true,
                List.of("Tech Reviews", "Podcasts", "YouTube Collabs", "Tutorials"));

        User u4 = createCreator("Meera Nair", "meera.frames", "meera@creatorly.in", encodedPw,
                "Portrait & street photographer obsessed with golden hour lighting and monochrome storytelling.",
                "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300&h=300&fit=crop",
                "Mumbai", "Photography", "Travel", "meera.frames", 41000, 310, 290,
                "Photography, Reels", "Photo Walks, Travel Vlogs, Reels Collab", "Mumbai / Pune", "Creative Professionals", 376, true,
                List.of("Photo Walks", "Travel Vlogs", "Reels Collab", "Cinematic Edits"));

        User u5 = createCreator("Kabir Malhotra", "kabir.fitlife", "kabir@creatorly.in", encodedPw,
                "Certified strength coach sharing home workouts, clean Indian meal prep & mobility routines.",
                "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=300&h=300&fit=crop",
                "Delhi", "Fitness", "Lifestyle", "kabir.fitlife", 78000, 260, 195,
                "Short Videos, Tutorials", "Workout Challenges, Reels Collab, Nutrition Talks", "Delhi NCR", "Fitness & Health", 620, true,
                List.of("Workout Challenges", "Reels Collab", "Nutrition Talks", "Podcasts"));

        User u6 = createCreator("Priya Kapoor", "priya.plates", "priya@creatorly.in", encodedPw,
                "Exploring street food gems, café aesthetics & 15-minute fusion recipes across Delhi.",
                "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=300&h=300&fit=crop",
                "Delhi", "Food", "Lifestyle", "priya.plates", 59000, 198, 410,
                "Reels, Vlogs", "Cafe Hopping, Reels Collab, Food Challenges", "Delhi NCR", "Foodies & Families", 445, true,
                List.of("Cafe Hopping", "Reels Collab", "Food Challenges", "Travel Vlogs"));

        User u7 = createCreator("Devansh Joshi", "devansh.plays", "devansh@creatorly.in", encodedPw,
                "Competitive FPS & story-mode gamer streaming nightly highlights and PC build guides.",
                "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=300&h=300&fit=crop",
                "Pune", "Gaming", "Technology", "devansh.plays", 85000, 164, 150,
                "Short Videos, Reviews", "Co-op Streams, Tech Reviews, YouTube Collabs", "Remote", "Gamers & Gen Z", 510, true,
                List.of("Co-op Streams", "Tech Reviews", "YouTube Collabs", "Podcasts"));

        User u8 = createCreator("Sneha Kulkarni", "sneha.glow", "sneha@creatorly.in", encodedPw,
                "Skincare science, affordable Indian beauty finds & honest product breakdowns.",
                "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=300&h=300&fit=crop",
                "Pune", "Beauty", "Fashion", "sneha.glow", 46000, 224, 380,
                "Reviews, Reels", "Product Swaps, Reels Collab, Lookbooks", "Pune / Mumbai", "Young Women", 390, false,
                List.of("Reels Collab", "Lookbooks", "Product Swaps", "Brand Shoots"));

        User u9 = createCreator("Vikramaditya Rao", "vikram.learns", "vikram@creatorly.in", encodedPw,
                "Simplifying data structures, system design & career prep for Indian engineering students.",
                "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=300&h=300&fit=crop",
                "Hyderabad", "Education", "Technology", "vikram.learns", 92000, 175, 130,
                "Educational Content, Tutorials", "Podcasts, Tutorials, YouTube Collabs", "Hyderabad / Remote", "Students & Developers", 705, true,
                List.of("Tutorials", "Podcasts", "YouTube Collabs", "Tech Reviews"));

        User u10 = createCreator("Riya Chatterjee", "riya.wanders", "riya@creatorly.in", encodedPw,
                "Solo backpacker documenting slow travel, heritage architecture & budget itineraries.",
                "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=300&h=300&fit=crop",
                "Kolkata", "Travel", "Lifestyle", "riya.wanders", 37000, 156, 275,
                "Vlogs, Photography", "Travel Vlogs, Photo Walks, Reels Collab", "Pan India", "Millennials & Travelers", 318, false,
                List.of("Travel Vlogs", "Photo Walks", "Reels Collab", "Brand Shoots"));

        User u11 = createCreator("Arjun Rathore", "arjun.atelier", "arjun@creatorly.in", encodedPw,
                "Digital illustrator, UI motion designer & typography nerd creating visual art daily.",
                "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?w=300&h=300&fit=crop",
                "Jaipur", "Art and Design", "Photography", "arjun.atelier", 29500, 240, 340,
                "Photography, Tutorials", "Art Challenges, Brand Shoots, Tutorials", "Jaipur / Remote", "Designers & Creatives", 265, false,
                List.of("Art Challenges", "Brand Shoots", "Tutorials", "Photo Walks"));

        User u12 = createCreator("Nisha Menon", "nisha.acoustic", "nisha@creatorly.in", encodedPw,
                "Indie singer-songwriter crafting acoustic covers & original lo-fi Hindi/English tracks.",
                "https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?w=300&h=300&fit=crop",
                "Bengaluru", "Music", "Entertainment", "nisha.acoustic", 54000, 132, 260,
                "Short Videos, Reels", "Acoustic Jams, Reels Collab, Podcasts", "Bengaluru", "Music Lovers", 410, false,
                List.of("Acoustic Jams", "Reels Collab", "Podcasts", "Cinematic Edits"));

        User u13 = createCreator("Siddharth Jain", "sid.startups", "siddharth@creatorly.in", encodedPw,
                "Breaking down D2C brands, bootstrap playbooks & personal finance for young founders.",
                "https://images.unsplash.com/photo-1560250097-0b93528c311a?w=300&h=300&fit=crop",
                "Indore", "Business", "Education", "sid.startups", 61000, 148, 205,
                "Educational Content, Short Videos", "Podcasts, YouTube Collabs, Interviews", "Indore / Remote", "Founders & Professionals", 480, false,
                List.of("Podcasts", "YouTube Collabs", "Tutorials", "Interviews"));

        User u14 = createCreator("Tanya Bhatia", "tanya.vibes", "tanya@creatorly.in", encodedPw,
                "Everyday lifestyle, aesthetic room makeovers & candid weekend vlogs from Chandigarh.",
                "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?w=300&h=300&fit=crop",
                "Chandigarh", "Lifestyle", "Fashion", "tanya.vibes", 44000, 184, 390,
                "Lifestyle Content, Vlogs", "Reels Collab, Cafe Hopping, Lookbooks", "Chandigarh / Delhi", "Gen Z & Young Adults", 342, false,
                List.of("Reels Collab", "Cafe Hopping", "Lookbooks", "Brand Shoots"));

        User u15 = createCreator("Karthik Subramanian", "karthik.eats", "karthik@creatorly.in", encodedPw,
                "Filter coffee connoisseur & South Indian culinary explorer reviewing authentic kitchens.",
                "https://images.unsplash.com/photo-1506277886164-e25aa3f4ef7f?w=300&h=300&fit=crop",
                "Chennai", "Food", "Travel", "karthik.eats", 51000, 210, 315,
                "Vlogs, Reels", "Food Challenges, Travel Vlogs, Cafe Hopping", "Chennai / Bengaluru", "Foodies & Travelers", 395, false,
                List.of("Food Challenges", "Travel Vlogs", "Cafe Hopping", "Reels Collab"));

        User u16 = createCreator("Zoya Siddiqui", "zoya.cinema", "zoya@creatorly.in", encodedPw,
                "Pop-culture commentary, indie film essays & fun creator sketches.",
                "https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?w=300&h=300&fit=crop",
                "Hyderabad", "Entertainment", "Lifestyle", "zoya.cinema", 67000, 178, 305,
                "Short Videos, Reels", "Sketches, Podcasts, Reels Collab", "Hyderabad / Mumbai", "Gen Z & Film Buffs", 468, false,
                List.of("Sketches", "Podcasts", "Reels Collab", "Cinematic Edits"));

        // Seed 6 Collaboration Requests
        CollaborationRequest c1 = saveCollab(u4, u1, "Monsoon Mumbai Golden Hour Reel Series",
                "Hey Aarav! Love your travel transitions. Would love to co-shoot a 3-part Mumbai monsoon reel series together.", CollaborationStatus.ACCEPTED);
        CollaborationRequest c2 = saveCollab(u2, u1, "Goa Weekend Fashion + Travel Lookbook",
                "Hi Aarav, planning a 2-day coastal shoot next month. Your cinematic framing would elevate the lookbook!", CollaborationStatus.PENDING);
        CollaborationRequest c3 = saveCollab(u1, u10, "Pan-India Hidden Gems Collaborative Carousel",
                "Hi Riya! Let's combine West + East India hidden travel spots into a joint reel & carousel.", CollaborationStatus.PENDING);
        CollaborationRequest c4 = saveCollab(u1, u12, "Original Acoustic Track for Travel Short Film",
                "Hey Nisha, your acoustic covers are amazing! Would you like to score my upcoming Ladakh short reel?", CollaborationStatus.ACCEPTED);
        CollaborationRequest c5 = saveCollab(u3, u9, "System Design + Hardware Setup Podcast Episode",
                "Vikram, let's record a 25-min podcast on student developer setups and interview prep.", CollaborationStatus.ACCEPTED);
        CollaborationRequest c6 = saveCollab(u6, u15, "North vs South Street Food Reel Swap",
                "Karthik, let's do a split-screen Delhi Chaat vs Chennai Dosa reel collaboration!", CollaborationStatus.PENDING);

        // Seed Messages for Accepted Collaborations
        saveMessage(c1, u4, u1, "Thanks for accepting Aarav! Are you free this Saturday morning near Marine Drive?");
        saveMessage(c1, u1, u4, "Hey Meera! Yes, 6:30 AM golden hour works perfectly. I'll bring my gimbal and ND filters.");
        saveMessage(c1, u4, u1, "Awesome! Let's finalize the 3 transitions we want to test before Friday evening.");
        saveMessage(c4, u1, u12, "Hi Nisha! Thrilled you're on board. I'll share the rough 45-second cut tonight.");
        saveMessage(c4, u12, u1, "Sounds great Aarav! I already have a soft fingerstyle guitar progression in mind.");

        // Seed Notifications for Aarav (u1)
        saveNotif(u1, "COLLAB_REQUEST", "Ananya Sharma (@ananya.styles) sent you a collaboration request: 'Goa Weekend Fashion + Travel Lookbook'", c2.getId(), false);
        saveNotif(u1, "COLLAB_ACCEPTED", "Nisha Menon accepted your collaboration request! You can now message them.", c4.getId(), false);
        saveNotif(u1, "NEW_MESSAGE", "New message from Meera Nair: Awesome! Let's finalize the 3 transitions we want to test...", c1.getId(), false);
        saveNotif(u1, "COLLAB_ACCEPTED", "You are now connected with Meera Nair for Monsoon Mumbai Golden Hour Reel Series.", c1.getId(), true);

        // Seed Creator Feed Posts (Demo Data)
        savePost(u2, "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=700&h=520&fit=crop",
                "Monochrome street-style edit shot in Bandra. Looking for a videographer for our festive capsule reel!",
                "Fashion", "Looking for Reels Videographer in Mumbai", 1420);
        savePost(u4, "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=700&h=520&fit=crop",
                "Golden hour silhouettes along the Konkan coast. Open to joint photo walks and travel mini-docs.",
                "Photography", "Open for Travel & Portrait Collabs", 1185);
        savePost(u3, "https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=700&h=520&fit=crop",
                "Minimal desk setup 2026 edition! Collaborating with coding & productivity creators for a setup tour series.",
                "Technology", "Seeking Tech & Edu Creators for Setup Series", 2310);
        savePost(u6, "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=700&h=520&fit=crop",
                "Tasted 5 artisanal cafes in Hauz Khas today. Who wants to co-host a weekend food trail vlog?",
                "Food", "Weekend Food Vlog Partner Wanted", 1890);
        savePost(u5, "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?w=700&h=520&fit=crop",
                "20-minute no-equipment mobility flow. Looking for nutrition & lifestyle creators for a 14-day challenge.",
                "Fitness", "14-Day Wellness Challenge Co-Host", 2640);
        savePost(u10, "https://images.unsplash.com/photo-1524492412937-b28074a5d7da?w=700&h=520&fit=crop",
                "Sunrise over heritage courtyards. Planning a pan-India slow travel carousel with fellow storytellers.",
                "Travel", "Pan-India Travel Carousel Collab", 1560);
    }

    private void seedNiches() {
        List<String> niches = List.of(
                "Fashion", "Lifestyle", "Travel", "Fitness", "Food", "Photography",
                "Gaming", "Technology", "Beauty", "Education", "Entertainment",
                "Business", "Art and Design", "Music", "Other"
        );
        for (String name : niches) {
            if (nicheRepo.findByNicheNameIgnoreCase(name).isEmpty()) {
                nicheRepo.save(new Niche(name, name + " content creators and collaborators"));
            }
        }
    }

    private User createCreator(String fullName, String username, String email, String encodedPw,
                               String bio, String avatar, String location, String primaryNiche, String secondaryNiche,
                               String igUser, int followers, int posts, int following, String contentType,
                               String collabPrefs, String prefLoc, String audienceCat, int views, boolean featured,
                               List<String> interests) {
        User u = new User();
        u.setFullName(fullName);
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(encodedPw);
        u.setRole("ROLE_CREATOR");
        u = userRepo.save(u);

        CreatorProfile p = new CreatorProfile();
        p.setUser(u);
        p.setBio(bio);
        p.setProfilePicture(avatar);
        p.setLocation(location);
        p.setCountry("India");
        p.setPrimaryNiche(primaryNiche);
        p.setSecondaryNiche(secondaryNiche);
        p.setInstagramUsername(igUser);
        p.setFollowerCount(followers);
        p.setPostsCount(posts);
        p.setFollowingCount(following);
        p.setContentType(contentType);
        p.setCollaborationPreferences(collabPrefs);
        p.setPreferredCollabLocation(prefLoc);
        p.setAudienceCategory(audienceCat);
        p.setProfileVisibility("PUBLIC");
        p.setProfileViews(views);
        p.setFeatured(featured);
        profileRepo.save(p);

        for (String interest : interests) {
            interestRepo.save(new UserInterest(u, interest));
        }
        return u;
    }

    private CollaborationRequest saveCollab(User sender, User receiver, String idea, String msg, CollaborationStatus status) {
        CollaborationRequest c = new CollaborationRequest();
        c.setSender(sender);
        c.setReceiver(receiver);
        c.setCollaborationIdea(idea);
        c.setMessage(msg);
        c.setStatus(status);
        return collabRepo.save(c);
    }

    private void saveMessage(CollaborationRequest collab, User sender, User receiver, String text) {
        Message m = new Message();
        m.setCollaborationRequest(collab);
        m.setSender(sender);
        m.setReceiver(receiver);
        m.setMessageContent(text);
        m.setIsRead(false);
        messageRepo.save(m);
    }

    private void saveNotif(User user, String type, String msg, Long entityId, boolean read) {
        Notification n = new Notification();
        n.setUser(user);
        n.setNotificationType(type);
        n.setNotificationMessage(msg);
        n.setRelatedEntityId(entityId);
        n.setIsRead(read);
        notifRepo.save(n);
    }

    private void savePost(User user, String img, String caption, String niche, String call, int likes) {
        CreatorPost post = new CreatorPost();
        post.setUser(user);
        post.setImageUrl(img);
        post.setCaption(caption);
        post.setNiche(niche);
        post.setCollabCall(call);
        post.setLikesCount(likes);
        postRepo.save(post);
    }
}
