Jeeva Bindu 

JEEVA-BINDU: Complete Standard Operating Procedure (SOP)
Rapid Response Blood Donor Directory - Android Development Guide
📋 TABLE OF CONTENTS
Executive Summary
Detailed Screen Prompts for AI Agent
Screen Connectivity & Navigation Flow
Backend Architecture & Firebase Configuration
UI/UX Design System
Development Checklist
Testing & Deployment Protocol
Sample Code Snippets
Final Deliverables
Project Success Criteria Summary
1. EXECUTIVE SUMMARY
Project Name: Jeeva-Bindu (Drop of Life)
Target Platform: Android (Jetpack Compose)
Backend: Firebase (Auth, Firestore, Cloud Messaging)
Core Purpose: Location-first blood donor matching for taluka-level hospitals within Golden Hour (60 minutes)

Key Metrics:
Emergency alert delivery: ≤5 seconds
Target users: Donors + Hospital Staff
Coverage: Taluka/Panchayat level (rural India)
Eligibility tracking: 90-day automatic countdown
2. DETAILED SCREEN PROMPTS FOR AI AGENT
🔐 SCREEN 1: AUTHENTICATION & ROLE SELECTION
Prompt ID: SCREEN_AUTH_001

text

Create a Firebase Phone Authentication screen in Jetpack Compose with the following specifications:

VISUAL DESIGN:
- Soft gradient background: Surgical White (#FAFAFA) to light Cobalt Blue (#E3F2FD)
- Center-aligned blood drop logo (vector drawable, 120dp size)
- App tagline: "Saving Lives One Alert at a Time" in Slate Grey (#475569)
- Ultra-rounded Material 3 buttons with 32dp corner radius

AUTHENTICATION FLOW:
1. Phone number input field with +91 country code prefix
2. "Send OTP" button triggers Firebase Phone Auth
3. OTP input screen (6-digit code entry)
4. On successful verification, query Firestore 'users' collection by phone number

ROLE SELECTION LOGIC:
- If user exists in database: redirect to their existing dashboard (Donor or Hospital)
- If new user: show two choice cards:
  Card 1: "I want to DONATE blood" → Navigate to Donor Registration
  Card 2: "I'm posting for a HOSPITAL" → Navigate to Hospital Registration

FIRESTORE SCHEMA CHECK:
Collection: users
Document ID: phoneNumber
Fields to check: { role: "donor" | "hospital", registrationComplete: boolean }

COLOR TOKENS:
- Primary action button: Cobalt Blue (#2563EB)
- Text input borders: Slate Grey (#64748B)
- Success indicator: Green (#22C55E)
- Error state: Emergency Red (#EF4444)

ACCESSIBILITY:
- Minimum touch target: 48dp
- High contrast text: WCAG AA compliant
- Screen reader labels for all interactive elements
👤 SCREEN 2A: DONOR REGISTRATION
Prompt ID: SCREEN_DONOR_REG_002

text

Build a multi-step Donor Registration form using Jetpack Compose with the following requirements:

FORM FIELDS (Vertical Layout):
1. Full Name (TextField, capitalized input)
2. Age (Number picker, range 18-65)
3. Blood Group (Dropdown with options: A+, A-, B+, B-, O+, O-, AB+, AB-)
4. Gender (Radio buttons: Male, Female, Other)
5. Location (Autocomplete TextField with predefined panchayat/town list)
6. Pin Code (6-digit number input)

DATA VALIDATION:
- Name: Minimum 3 characters, alphabets only
- Age: Must be ≥18 and ≤65
- All fields mandatory before enabling "Register" button

FIRESTORE SAVE OPERATION:
Collection: donors
Document ID: phoneNumber
Data Model:
{
  name: String,
  age: Int,
  bloodGroup: String,
  gender: String,
  location: String,
  pinCode: String,
  phoneNumber: String,
  registrationDate: Timestamp,
  lastDonationDate: null,
  status: "AVAILABLE", // AVAILABLE | INELIGIBLE
  donationCount: 0,
  role: "donor"
}

FCM TOPIC SUBSCRIPTION:
After registration, subscribe user to FCM topic: "${bloodGroup}_${location}"
Example: "O+_Kolar" or "AB-_Mulbagal"

UI COMPONENTS:
- Progress indicator showing Step 1 of 1
- "Register as Donor" button (disabled until all fields valid)
- Privacy notice: "Your phone number is kept private"

POST-REGISTRATION ACTION:
Navigate to Donor Dashboard (Screen 3)
👤 SCREEN 2B: HOSPITAL REGISTRATION
Prompt ID: SCREEN_HOSPITAL_REG_003

text

Create a Hospital Staff Registration screen in Jetpack Compose:

FORM FIELDS:
1. Hospital Name (TextField, autocomplete from predefined list)
2. Staff Name (TextField)
3. Department (Dropdown: Emergency, Blood Bank, ICU, General Ward)
4. Location/Address (TextField with location picker)
5. Verification Code (6-digit hospital-specific code for authentication)

VERIFICATION LOGIC:
- Hospital codes stored in Firestore collection 'hospital_codes'
- Validate entered code against hospital name
- If invalid: show error "Unauthorized - Contact Administrator"

FIRESTORE SAVE OPERATION:
Collection: hospitals
Document ID: phoneNumber
Data Model:
{
  hospitalName: String,
  staffName: String,
  department: String,
  location: String,
  phoneNumber: String,
  verificationCode: String (encrypted),
  registrationDate: Timestamp,
  activeRequests: 0,
  role: "hospital"
}

POST-REGISTRATION ACTION:
Navigate to Hospital Dashboard (Screen 4)
📊 SCREEN 3: DONOR DASHBOARD (Emergency Feed)
Prompt ID: SCREEN_DONOR_DASH_004

text

Build a high-density information dashboard for Donors using Jetpack Compose LazyColumn:

HEADER SECTION:
- Greeting: "Hello, [Name] 👋" (Bold, 24sp)
- Status indicator: 
  - Green ring avatar if status == "AVAILABLE"
  - Red ring with countdown timer if status == "INELIGIBLE"

TOP STATS ROW (3 Cards):
Card 1: "Active Alerts" - Real-time count from Firestore
Card 2: "Your Donations" - donationCount from user profile
Card 3: "Local Donors" - Total donors in same location

EMERGENCY POSTS LIST (Real-time Firestore Query):
Collection: emergencyRequests
Query: where("status", "==", "ACTIVE")
       .orderBy("postedAt", "DESC")
       .limit(20)

EACH EMERGENCY POST CARD:
┌─────────────────────────────────────┐
│ 🏥 Hospital Name                    │
│ 🩸 O+ (Large badge, 32sp)           │
│ 📍 2.3 km away                      │
│ ⏱️ Posted 12 mins ago               │
│ 👥 3 donors responded               │
│                                     │
│ [VIEW DETAILS] button               │
└─────────────────────────────────────┘

CRITICAL URGENCY INDICATOR:
If request field 'urgency' == "CRITICAL":
- Add pulsing animation to card border (Emergency Red #EF4444)
- Show "🚨 CRITICAL" badge at top-right

FLOATING ACTION BUTTON:
- Gemini AI chat icon at bottom-right
- OnClick: Open AI Assistant overlay (Screen 7)

FIRESTORE REAL-TIME LISTENER:
emergencyRequests.whereEqualTo("bloodGroup", userBloodGroup)
                 .whereIn("location", nearbyLocations)
                 .addSnapshotListener { ... }

PULL-TO-REFRESH:
Swipe down to manually refresh emergency list

EMPTY STATE:
If no active requests: Show illustration with text "No emergencies right now. You're a hero on standby! 💚"
🏥 SCREEN 4: HOSPITAL DASHBOARD (Request Management)
Prompt ID: SCREEN_HOSPITAL_DASH_005

text

Create a Hospital Staff dashboard with two tabs in Jetpack Compose:

TAB 1: POST NEW REQUEST
━━━━━━━━━━━━━━━━━━━━━━
Form Fields:
1. Blood Group (Dropdown with visual blood type icons)
2. Units Needed (Number stepper, 1-10 units)
3. Urgency Level (Chips: Normal / Critical)
4. Additional Notes (Optional TextField, max 200 chars)
5. Hospital Location (Auto-filled from registration, editable)

"POST EMERGENCY" Button:
OnClick Action:
1. Create Firestore document in 'emergencyRequests' collection
2. Trigger FCM notification to topic "${bloodGroup}_${location}"
3. Show success toast: "Alert sent to [X] donors"

Firestore Document Schema:
{
  requestId: auto-generated,
  hospitalName: String,
  bloodGroup: String,
  unitsNeeded: Int,
  urgency: "NORMAL" | "CRITICAL",
  notes: String,
  location: GeoPoint,
  postedAt: Timestamp,
  status: "ACTIVE",
  responderCount: 0,
  responders: [] // Array of donor IDs
}

TAB 2: ACTIVE REQUESTS
━━━━━━━━━━━━━━━━━━━━━━
Display all hospital's active requests as cards:

EACH REQUEST CARD:
┌─────────────────────────────────────┐
│ 🩸 O+ | 3 Units                     │
│ ⏱️ Posted 45 mins ago               │
│ 👥 5 donors responded               │
│                                     │
│ [VIEW RESPONDERS] button            │
│ [MARK FULFILLED] button             │
└─────────────────────────────────────┘

VIEW RESPONDERS → Navigate to Screen 6 (Responder List)

MARK FULFILLED:
- Update Firestore: status = "FULFILLED"
- Remove from active list
- Send thank-you FCM to all responders

REAL-TIME RESPONDER COUNT:
Use Firestore snapshot listener to update responder count automatically
🔍 SCREEN 5: EMERGENCY DETAIL VIEW (Donor Side)
Prompt ID: SCREEN_EMERGENCY_DETAIL_006

text

Design a full-screen Emergency Detail view triggered when donor taps an alert card:

HERO SECTION:
- Large blood group badge (96dp, center-aligned)
- Hospital name (24sp, bold)
- Urgency banner: 
  - "CRITICAL EMERGENCY" (Red background) if urgency == "CRITICAL"
  - "Standard Request" (Blue background) otherwise

INFORMATION GRID:
┌────────────────┬────────────────┐
│ 📍 Distance    │ ⏱️ Time Posted │
│ 2.3 km         │ 23 mins ago    │
├────────────────┼────────────────┤
│ 🩸 Units       │ 👥 Responders  │
│ 3 units        │ 7 people       │
└────────────────┴────────────────┘

LOCATION MAP:
- Embedded Google Maps view (200dp height)
- Show hospital location marker
- Show route from donor's current location
- OnClick: Open in Google Maps app for navigation

NOTES SECTION:
If hospital added notes, display in a light grey card

PRIMARY ACTION BUTTON (Conditional):
IF donor.status == "AVAILABLE":
  Show large green button: "I'M COMING" (full width, 56dp height)
  OnClick:
    1. Update Firestore emergencyRequests/[requestId]:
       - Increment responderCount
       - Add donor ID to responders array
    2. Show confirmation dialog: "Thank you! Hospital will contact you shortly."
    3. Send FCM to hospital staff
    4. Navigate back to dashboard

ELSE IF donor.status == "INELIGIBLE":
  Show disabled grey button: "You donated recently (XX days left)"
  Display countdown: "Eligible again on [Date]"

SECONDARY ACTIONS:
- "Call Hospital" button → Intent to dial hospital number
- "Share Alert" button → Share via WhatsApp/SMS

BACK BUTTON:
Material 3 back arrow at top-left
👥 SCREEN 6: RESPONDER MANAGEMENT (Hospital Side)
Prompt ID: SCREEN_RESPONDER_LIST_007

text

Create a Responder Management screen for hospital staff:

HEADER:
- Blood group and units needed (summary bar)
- Total responders count
- Filter chips: "All" | "Coming" | "Confirmed"

RESPONDER LIST (LazyColumn):
Each responder card shows:
┌─────────────────────────────────────┐
│ 👤 Donor Name                       │
│ 📞 [Hidden - Click to Reveal]       │
│ 📍 1.2 km away                      │
│ ⏱️ Responded 5 mins ago             │
│                                     │
│ [CONTACT VIA WHATSAPP] button       │
│ [CALL] button                       │
│ [MARK AS CONFIRMED] button          │
└─────────────────────────────────────┘

FIRESTORE QUERY:
emergencyRequests/[requestId]/responders (subcollection)
Join with donors collection to get donor details

CONTACT VIA WHATSAPP:
OnClick:
- Intent to open WhatsApp with pre-filled message:
  "Hello [Name], thank you for responding to our emergency blood request for [Blood Group]. 
   Can you reach [Hospital Name] within the next 30 minutes?"

CALL BUTTON:
OnClick:
- Show confirmation dialog with donor's phone number
- Intent to dial number

MARK AS CONFIRMED:
OnClick:
- Update donor document: lastDonationDate = today, status = "INELIGIBLE"
- Calculate nextEligibleDate = today + 90 days
- Decrement emergency request unitsNeeded
- If unitsNeeded == 0: Auto-mark request as FULFILLED

PRIVACY COMPLIANCE:
- Phone numbers initially hidden
- Require button click to reveal (audit trail)
- Log all contact attempts in Firestore 'contactLogs' collection
👤 SCREEN 7: DONOR PROFILE & ELIGIBILITY
Prompt ID: SCREEN_DONOR_PROFILE_008

text

Build a comprehensive Donor Profile screen:

HEADER SECTION:
- Avatar with status ring:
  - Green (#22C55E) ring if status == "AVAILABLE"
  - Red (#EF4444) ring if status == "INELIGIBLE"
- Name and blood group badge
- Edit profile icon (top-right)

STATUS CARD (Prominent):
IF status == "AVAILABLE":
  ✅ Ready to Donate
  "You can donate blood anytime"
  Green background gradient

ELSE IF status == "INELIGIBLE":
  ⏳ Recovery Period
  "Next eligible date: [DD MMM YYYY]"
  Circular progress indicator showing days remaining / 90
  Red-to-green gradient

STATS GRID:
┌────────────────┬────────────────┐
│ 💉 Donations   │ 🏆 Rank        │
│ 12 times       │ #23 in Kolar   │
├────────────────┼────────────────┤
│ 📅 Last        │ 🎯 Next        │
│ 15 Jan 2024    │ 15 Apr 2024    │
└────────────────┴────────────────┘

DONATION HISTORY (Collapsible):
Timeline view showing:
- Date of donation
- Hospital name
- Blood group
- Units donated

MARK DONATED BUTTON:
OnClick:
1. Show confirmation dialog: 
   "Did you donate blood today?
    This will mark you ineligible for 90 days."
2. If confirmed:
   - Update Firestore: 
     lastDonationDate = Timestamp.now()
     status = "INELIGIBLE"
     donationCount += 1
   - Calculate: nextEligibleDate = today + 90 days
3. Show success message with countdown timer

SETTINGS SECTION:
- Toggle: "Enable push notifications"
- Toggle: "Available for emergency calls"
- Button: "Change location"
- Button: "Update blood group" (requires admin approval)

LOGOUT BUTTON:
- Firebase Auth sign out
- Clear local cache
- Navigate to authentication screen
🤖 SCREEN 8: JEEVA AI ASSISTANT (Optional - Good to Have)
Prompt ID: SCREEN_AI_CHAT_009

text

Integrate Google Gemini API chatbot for blood donation FAQs:

UI LAYOUT:
- Bottom sheet overlay (70% screen height)
- Chat bubble interface (sender/receiver design)
- Input field with send button at bottom
- "Suggested questions" chips at top

SUGGESTED QUESTIONS:
- "Who can donate blood?"
- "How often can I donate?"
- "What to eat before donating?"
- "Can I donate during medication?"

GEMINI API INTEGRATION:
Endpoint: Gemini 1.5 Flash
System Prompt:
"You are Jeeva, a helpful assistant for the Jeeva-Bindu blood donation app. 
Answer questions about blood donation eligibility, health requirements, 
and donation process in simple language. Keep responses under 100 words. 
If asked about medical conditions, advise consulting a doctor. 
You serve users in rural Karnataka, India."

MESSAGE FLOW:
1. User types question or taps suggestion
2. Show loading indicator
3. Stream Gemini response word-by-word
4. Display in chat bubble with timestamp

MULTILINGUAL SUPPORT:
- Detect language: Kannada or English
- Use language-specific system prompts
- Fallback to English if detection fails

RATE LIMITING:
- Max 5 queries per user per day (free tier)
- Show upgrade prompt if limit reached

CLOSE BUTTON:
Swipe down or tap X to dismiss overlay
3. SCREEN CONNECTIVITY & NAVIGATION FLOW
text

┌─────────────────────────────────────────────────────────────┐
│                    APP NAVIGATION GRAPH                      │
└─────────────────────────────────────────────────────────────┘

START
  │
  ▼
┌─────────────────┐
│  Screen 1       │
│  AUTH & ROLE    │◄──── User clicks "Logout" from any screen
└────────┬────────┘
         │
         ├─── New User ───┬─── "I'm a Donor" ───► Screen 2A (Donor Reg)
         │                │                              │
         │                └─── "I'm Hospital" ──► Screen 2B (Hospital Reg)
         │                                               │
         └─── Existing User ─┬─── role=="donor" ────────┤
                             │                            ▼
                             └─── role=="hospital" ──► Screen 4 (Hospital Dashboard)
                                                          │
                                                          ├─► Tab 1: Post Request
                                                          │     │
                                                          │     └─► Screen 6 (Responder List)
                                                          │
                                                          └─► Tab 2: Active Requests
                                                          
┌─────────────────┐
│  Screen 3       │◄──── After Donor Registration
│  DONOR DASH     │
└────────┬────────┘
         │
         ├─► Tap Emergency Card ───► Screen 5 (Detail View)
         │                                 │
         │                                 └─► "I'm Coming" ───► Update Firestore
         │                                                           │
         │                                                           └─► Back to Screen 3
         │
         ├─► Tap Profile Icon ────► Screen 7 (Donor Profile)
         │                                 │
         │                                 └─► "Mark Donated" ───► Update Eligibility
         │
         └─► Tap AI Icon ──────────► Screen 8 (AI Assistant)

════════════════════════════════════════════════════════════════

NAVIGATION IMPLEMENTATION (Jetpack Compose):

@Composable
fun JeevaBinduNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "auth"
    ) {
        composable("auth") { AuthScreen(navController) }
        composable("donor_registration") { DonorRegistrationScreen(navController) }
        composable("hospital_registration") { HospitalRegistrationScreen(navController) }
        composable("donor_dashboard") { DonorDashboardScreen(navController) }
        composable("hospital_dashboard") { HospitalDashboardScreen(navController) }
        composable("emergency_detail/{requestId}") { backStackEntry ->
            EmergencyDetailScreen(
                requestId = backStackEntry.arguments?.getString("requestId"),
                navController = navController
            )
        }
        composable("responder_list/{requestId}") { backStackEntry ->
            ResponderListScreen(
                requestId = backStackEntry.arguments?.getString("requestId"),
                navController = navController
            )
        }
        composable("donor_profile") { DonorProfileScreen(navController) }
        dialog("ai_assistant") { AIAssistantDialog(navController) }
    }
}
4. BACKEND ARCHITECTURE & FIREBASE CONFIGURATION
4.1 Firebase Collections Schema
text

FIRESTORE DATABASE STRUCTURE:

📁 users (Collection)
│
├── 📄 +919876543210 (Document - Phone Number as ID)
│   ├── role: "donor"
│   ├── name: "Rajesh Kumar"
│   ├── registrationComplete: true
│   └── ... (role-specific fields below)
│
└── ... (other users)

📁 donors (Collection)
│
├── 📄 +919876543210 (Document)
│   ├── name: "Rajesh Kumar"
│   ├── age: 28
│   ├── bloodGroup: "O+"
│   ├── gender: "Male"
│   ├── location: "Kolar"
│   ├── pinCode: "563101"
│   ├── phoneNumber: "+919876543210"
│   ├── registrationDate: Timestamp
│   ├── lastDonationDate: Timestamp | null
│   ├── nextEligibleDate: Timestamp | null
│   ├── status: "AVAILABLE" | "INELIGIBLE"
│   ├── donationCount: 3
│   ├── fcmToken: "xxx...xxx"
│   └── fcmTopics: ["O+_Kolar", "O+_Karnataka"]
│
└── ... (other donors)

📁 hospitals (Collection)
│
├── 📄 +919123456789 (Document)
│   ├── hospitalName: "Kolar District Hospital"
│   ├── staffName: "Dr. Priya Sharma"
│   ├── department: "Emergency"
│   ├── location: GeoPoint(13.1362, 78.1292)
│   ├── address: "Kolar, Karnataka 563101"
│   ├── phoneNumber: "+919123456789"
│   ├── verificationCode: "ENCRYPTED_CODE"
│   ├── registrationDate: Timestamp
│   ├── activeRequests: 2
│   └── fcmToken: "yyy...yyy"
│
└── ... (other hospitals)

📁 emergencyRequests (Collection)
│
├── 📄 req_20240115_001 (Document)
│   ├── requestId: "req_20240115_001"
│   ├── hospitalId: "+919123456789"
│   ├── hospitalName: "Kolar District Hospital"
│   ├── bloodGroup: "O+"
│   ├── unitsNeeded: 3
│   ├── urgency: "CRITICAL" | "NORMAL"
│   ├── notes: "Patient in ICU, urgent"
│   ├── location: GeoPoint
│   ├── address: "Kolar, Karnataka"
│   ├── postedAt: Timestamp
│   ├── status: "ACTIVE" | "FULFILLED" | "CANCELLED"
│   ├── responderCount: 7
│   ├── responders: [
│   │     {
│   │       donorId: "+919876543210",
│   │       respondedAt: Timestamp,
│   │       status: "COMING" | "CONFIRMED" | "CANCELLED"
│   │     }
│   │   ]
│   └── fulfilledAt: Timestamp | null
│
└── ... (other requests)

📁 contactLogs (Collection - Audit Trail)
│
├── 📄 log_20240115_001 (Document)
│   ├── hospitalId: "+919123456789"
│   ├── donorId: "+919876543210"
│   ├── requestId: "req_20240115_001"
│   ├── contactMethod: "WHATSAPP" | "CALL"
│   ├── timestamp: Timestamp
│   └── initiatedBy: "hospital_staff"
│
└── ... (other logs)

📁 hospital_codes (Collection - Admin Only)
│
├── 📄 kolar_district_hospital
│   ├── hospitalName: "Kolar District Hospital"
│   ├── verificationCode: "KDH2024"
│   └── isActive: true
│
└── ... (other hospitals)
4.2 Firestore Security Rules
JavaScript

rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper function to check authentication
    function isAuthenticated() {
      return request.auth != null;
    }
    
    // Helper function to check if user is donor
    function isDonor() {
      return isAuthenticated() && 
             get(/databases/$(database)/documents/users/$(request.auth.token.phone_number)).data.role == "donor";
    }
    
    // Helper function to check if user is hospital
    function isHospital() {
      return isAuthenticated() && 
             get(/databases/$(database)/documents/users/$(request.auth.token.phone_number)).data.role == "hospital";
    }
    
    // Users collection - users can only read/write their own document
    match /users/{phoneNumber} {
      allow read, write: if isAuthenticated() && request.auth.token.phone_number == phoneNumber;
    }
    
    // Donors collection
    match /donors/{donorId} {
      allow read: if isAuthenticated(); // All authenticated users can read donor list
      allow create, update: if isAuthenticated() && request.auth.token.phone_number == donorId;
      allow delete: if false; // No deletion allowed
    }
    
    // Hospitals collection
    match /hospitals/{hospitalId} {
      allow read: if isAuthenticated();
      allow create, update: if isAuthenticated() && request.auth.token.phone_number == hospitalId;
      allow delete: if false;
    }
    
    // Emergency requests - hospitals can create, all can read
    match /emergencyRequests/{requestId} {
      allow read: if isAuthenticated();
      allow create: if isHospital();
      allow update: if isHospital() || isDonor(); // Donors can update responders array
      allow delete: if isHospital() && resource.data.hospitalId == request.auth.token.phone_number;
    }
    
    // Contact logs - append only audit trail
    match /contactLogs/{logId} {
      allow read: if isHospital();
      allow create: if isHospital();
      allow update, delete: if false; // Immutable logs
    }
    
    // Hospital codes - read only for registration verification
    match /hospital_codes/{codeId} {
      allow read: if isAuthenticated();
      allow write: if false; // Admin only via Firebase Console
    }
  }
}
4.3 Firebase Cloud Functions (Node.js)
JavaScript

const functions = require('firebase-functions');
const admin = require('firebase-admin');
admin.initializeApp();

/**
 * Cloud Function: Send FCM notification when emergency request is created
 */
exports.sendEmergencyAlert = functions.firestore
  .document('emergencyRequests/{requestId}')
  .onCreate(async (snap, context) => {
    const request = snap.data();
    const { bloodGroup, location, hospitalName, urgency } = request;
    
    // Construct FCM topic (e.g., "O+_Kolar")
    const topic = `${bloodGroup}_${location}`;
    
    // Build notification payload
    const payload = {
      notification: {
        title: urgency === 'CRITICAL' ? '🚨 CRITICAL BLOOD EMERGENCY' : '🩸 Blood Needed',
        body: `${bloodGroup} needed at ${hospitalName}. Tap to respond.`,
        sound: 'urgent_alert.mp3',
        priority: 'high',
        click_action: 'FLUTTER_NOTIFICATION_CLICK'
      },
      data: {
        requestId: context.params.requestId,
        bloodGroup: bloodGroup,
        hospitalName: hospitalName,
        urgency: urgency,
        route: 'emergency_detail'
      }
    };
    
    try {
      // Send to FCM topic
      const response = await admin.messaging().sendToTopic(topic, payload);
      console.log(`Sent to ${response.successCount} devices on topic ${topic}`);
      
      // Log notification sent
      await admin.firestore().collection('notificationLogs').add({
        requestId: context.params.requestId,
        topic: topic,
        sentAt: admin.firestore.FieldValue.serverTimestamp(),
        successCount: response.successCount,
        failureCount: response.failureCount
      });
      
      return response;
    } catch (error) {
      console.error('Error sending FCM:', error);
      throw new functions.https.HttpsError('internal', 'FCM send failed');
    }
  });

/**
 * Cloud Function: Auto-update donor eligibility after 90 days
 */
exports.updateDonorEligibility = functions.pubsub
  .schedule('every 24 hours')
  .onRun(async (context) => {
    const now = admin.firestore.Timestamp.now();
    
    // Find donors who became eligible today
    const ineligibleDonors = await admin.firestore()
      .collection('donors')
      .where('status', '==', 'INELIGIBLE')
      .where('nextEligibleDate', '<=', now)
      .get();
    
    const batch = admin.firestore().batch();
    let count = 0;
    
    ineligibleDonors.forEach((doc) => {
      batch.update(doc.ref, {
        status: 'AVAILABLE',
        lastDonationDate: null,
        nextEligibleDate: null
      });
      count++;
    });
    
    await batch.commit();
    console.log(`Updated ${count} donors to AVAILABLE status`);
    return null;
  });

/**
 * Cloud Function: Send thank you notification when request fulfilled
 */
exports.sendThankYouNotification = functions.firestore
  .document('emergencyRequests/{requestId}')
  .onUpdate(async (change, context) => {
    const beforeData = change.before.data();
    const afterData = change.after.data();
    
    // Check if status changed to FULFILLED
    if (beforeData.status !== 'FULFILLED' && afterData.status === 'FULFILLED') {
      const responders = afterData.responders || [];
      
      // Send individual notification to each responder
      const promises = responders.map(async (responder) => {
        const donorDoc = await admin.firestore().collection('donors').doc(responder.donorId).get();
        const fcmToken = donorDoc.data().fcmToken;
        
        if (fcmToken) {
          return admin.messaging().send({
            token: fcmToken,
            notification: {
              title: '💚 Thank You, Hero!',
              body: `The emergency at ${afterData.hospitalName} has been resolved. You saved a life today!`,
              sound: 'default'
            },
            data: {
              requestId: context.params.requestId,
              type: 'thank_you'
            }
          });
        }
      });
      
      await Promise.all(promises);
      console.log(`Sent thank you notifications to ${responders.length} donors`);
    }
    
    return null;
  });
4.4 Firebase Cloud Messaging Topics
text

FCM TOPIC NAMING CONVENTION:
Format: {bloodGroup}_{location}

Examples:
- O+_Kolar
- AB-_Mulbagal
- B+_Malur
- A+_Srinivasapura

SUBSCRIPTION LOGIC (Android - Kotlin):
fun subscribeToBloodGroupTopic(bloodGroup: String, location: String) {
    val topic = "${bloodGroup}_${location}"
    FirebaseMessaging.getInstance().subscribeToTopic(topic)
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("FCM", "Subscribed to topic: $topic")
            } else {
                Log.e("FCM", "Failed to subscribe to topic: $topic")
            }
        }
}

MULTI-LOCATION SUBSCRIPTION:
// Subscribe to nearby locations for better coverage
val nearbyLocations = listOf("Kolar", "Malur", "Bangarpet")
nearbyLocations.forEach { location ->
    subscribeToBloodGroupTopic(userBloodGroup, location)
}
5. UI/UX DESIGN SYSTEM
5.1 Color Palette
Kotlin

// colors.kt
object JeevaBinduColors {
    // Primary Colors
    val SurgicalWhite = Color(0xFFFAFAFA)
    val CobaltBlue = Color(0xFF2563EB)
    val SlateGrey = Color(0xFF475569)
    
    // Status Colors
    val EmergencyRed = Color(0xFFEF4444)
    val ReadyGreen = Color(0xFF22C55E)
    val IneligibleGrey = Color(0xFF9CA3AF)
    
    // Semantic Colors
    val CriticalPulse = Color(0xFFC0392B)
    val SuccessToast = Color(0xFF10B981)
    val WarningAmber = Color(0xFFF59E0B)
    
    // Blood Group Badge Colors
    val BloodTypeBackground = Color(0xFFFEE2E2) // Light red
    val BloodTypeText = Color(0xFF991B1B) // Dark red
}
5.2 Typography
Kotlin

// typography.kt
val JeevaBinduTypography = Typography(
    // Headers
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        color = JeevaBinduColors.SlateGrey
    ),
    
    // Body Text
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = JeevaBinduColors.SlateGrey
    ),
    
    // Button Text
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = 0.5.sp,
        color = Color.White
    ),
    
    // Emergency Badge
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        color = JeevaBinduColors.BloodTypeText
    )
)
5.3 Component Specifications
Kotlin

// Emergency Card Component
@Composable
fun EmergencyRequestCard(
    request: EmergencyRequest,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(
                width = if (request.urgency == "CRITICAL") 2.dp else 0.dp,
                color = if (request.urgency == "CRITICAL") {
                    JeevaBinduColors.EmergencyRed
                } else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Critical Badge
            if (request.urgency == "CRITICAL") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "Critical",
                        tint = JeevaBinduColors.EmergencyRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "CRITICAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = JeevaBinduColors.EmergencyRed,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Hospital Name
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocalHospital,
                    contentDescription = "Hospital",
                    tint = JeevaBinduColors.CobaltBlue
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    request.hospitalName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Blood Group Badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = JeevaBinduColors.BloodTypeBackground,
                modifier = Modifier.width(80.dp)
            ) {
                Text(
                    request.bloodGroup,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Distance
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Distance",
                        modifier = Modifier.size(16.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${request.distance} km",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                
                // Time Posted
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = "Time",
                        modifier = Modifier.size(16.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        request.timeAgo,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                
                // Responders
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.People,
                        contentDescription = "Responders",
                        modifier = Modifier.size(16.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${request.responderCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

// Status Avatar Component
@Composable
fun DonorStatusAvatar(
    name: String,
    status: String, // "AVAILABLE" or "INELIGIBLE"
    daysRemaining: Int? = null
) {
    Box(
        contentAlignment = Alignment.Center
    ) {
        // Status ring
        Canvas(modifier = Modifier.size(100.dp)) {
            drawCircle(
                color = if (status == "AVAILABLE") {
                    Color(0xFF22C55E)
                } else {
                    Color(0xFFEF4444)
                },
                radius = size.minDimension / 2,
                style = Stroke(width = 4.dp.toPx())
            )
        }
        
        // Avatar
        Surface(
            modifier = Modifier.size(88.dp),
            shape = CircleShape,
            color = JeevaBinduColors.SurgicalWhite
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    name.first().toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = JeevaBinduColors.CobaltBlue
                )
            }
        }
        
        // Countdown badge (if ineligible)
        if (status == "INELIGIBLE" && daysRemaining != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 10.dp),
                shape = RoundedCornerShape(12.dp),
                color = JeevaBinduColors.EmergencyRed
            ) {
                Text(
                    "$daysRemaining days",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
    }
}
6. DEVELOPMENT CHECKLIST
Phase 1: Project Setup (Day 1-2)
 Create new Android Studio project with Jetpack Compose
 Add Firebase dependencies to build.gradle
 Configure google-services.json
 Set up MVVM architecture folders:
ui/screens/
ui/components/
data/repository/
data/model/
viewmodel/
 Enable Firebase Phone Authentication in console
 Create test phone numbers for OTP simulation
 Set up Firestore database with collections
 Configure Firebase Cloud Messaging
 Add Material 3 theme with custom color palette
Phase 2: Authentication & Registration (Day 3-5)
 Implement Screen 1: Phone Auth UI
 Integrate Firebase Phone Auth SDK
 Build OTP verification flow
 Create role selection UI
 Implement Screen 2A: Donor Registration
 Implement Screen 2B: Hospital Registration
 Save user data to Firestore
 Handle registration validation
 Test authentication flow end-to-end
Phase 3: Core Features (Day 6-10)
 Implement Screen 3: Donor Dashboard
 Set up real-time Firestore listeners
 Create Emergency Request card component
 Implement Screen 4: Hospital Dashboard
 Build "Post Request" form
 Integrate FCM topic subscription
 Test push notification delivery
 Implement Screen 5: Emergency Detail View
 Build "I'm Coming" button logic
 Update responder count in real-time
Phase 4: Advanced Features (Day 11-13)
 Implement Screen 6: Responder Management
 Add WhatsApp integration
 Build call functionality
 Implement Screen 7: Donor Profile
 Create 90-day eligibility tracker
 Build donation history timeline
 Implement "Mark Donated" flow
 Add eligibility auto-reset logic
 Create contact audit logs
Phase 5: Optional Enhancements (Day 14-15)
 Integrate Gemini API (Screen 8)
 Build chatbot UI
 Add multilingual support
 Implement dark mode
 Create leaderboard feature
 Add donation camp announcements
 Optimize for low-connectivity scenarios
Phase 6: Testing & Refinement (Day 16-18)
 Unit test ViewModels
 Integration test Firestore operations
 UI test with Compose Testing
 Test FCM in background/foreground
 Verify 90-day calculation accuracy
 Test with multiple simultaneous users
 Performance profiling (memory/battery)
 Accessibility audit (TalkBack)
Phase 7: Deployment (Day 19-20)
 Generate signed APK
 Create Firebase App Distribution release
 Write user documentation
 Create demo video
 Prepare Play Store listing assets
 Submit for internal testing
 Collect feedback
 Final bug fixes
7. TESTING & DEPLOYMENT PROTOCOL
7.1 Test Scenarios
TEST CASE 1: Emergency Alert Speed
Objective: Verify FCM delivery within 5 seconds

Steps:

Hospital user posts emergency request (O+, Kolar)
Start timer
Donor user (O+, Kolar) receives notification
Stop timer
Success Criteria: Timer ≤ 5 seconds

TEST CASE 2: Eligibility Calculation
Objective: Verify 90-day rule accuracy

Steps:

Set donor lastDonationDate to 15 Jan 2024
Trigger "Mark Donated"
Check nextEligibleDate field
Expected Result: 15 Apr 2024 (exactly 90 days later)

TEST CASE 3: Duplicate Responder Prevention
Objective: Ensure "I'm Coming" increments count exactly once

Steps:

Donor taps "I'm Coming" button
Immediately tap again 5 times
Check Firestore responderCount field
Expected Result: Count = 1 (not 6)

TEST CASE 4: Location Filtering
Objective: Verify geographic filter accuracy

Steps:

Create emergency request in Kolar
Donor in Bangalore opens dashboard
Check if request appears
Expected Result: Request NOT visible (too far)

TEST CASE 5: Offline Mode
Objective: Verify app functions without internet

Steps:

Enable Airplane Mode
Open donor dashboard
Check if last synced data is visible
Expected Result: Last known emergency list displayed with "Offline" indicator

7.2 Firebase App Distribution Setup
Bash

# Install Firebase CLI
npm install -g firebase-tools

# Login to Firebase
firebase login

# Initialize App Distribution in project directory
firebase init appdistribution

# Upload APK for testing
firebase appdistribution:distribute app/build/outputs/apk/release/app-release.apk \
  --app 1:YOUR_APP_ID:android:YOUR_APP_HASH \
  --release-notes "v1.0 Beta - Emergency alert system with 90-day tracker" \
  --groups "internal-testers" \
  --token YOUR_CI_TOKEN
7.3 Performance Benchmarks
METRIC	TARGET	CRITICAL
FCM Delivery Time	≤ 5 sec	≤ 10 sec
Dashboard Load Time	≤ 2 sec	≤ 5 sec
Firestore Query Time	≤ 1 sec	≤ 3 sec
App Startup Time	≤ 3 sec	≤ 7 sec
Memory Usage (Idle)	≤ 50 MB	≤ 100 MB
Battery Drain (1hr)	≤ 3%	≤ 7%
APK Size	≤ 15 MB	≤ 25 MB
8. SAMPLE CODE SNIPPETS
8.1 90-Day Eligibility Calculation
Kotlin

// DonorRepository.kt
class DonorRepository(private val firestore: FirebaseFirestore) {
    
    fun markDonated(donorId: String) {
        val today = Date()
        val calendar = Calendar.getInstance()
        calendar.time = today
        calendar.add(Calendar.DAY_OF_YEAR, 90)
        val nextEligibleDate = calendar.time
        
        val updates = hashMapOf(
            "lastDonationDate" to Timestamp(today),
            "nextEligibleDate" to Timestamp(nextEligibleDate),
            "status" to "INELIGIBLE",
            "donationCount" to FieldValue.increment(1)
        )
        
        firestore.collection("donors")
            .document(donorId)
            .update(updates as Map<String, Any>)
            .addOnSuccessListener {
                Log.d("Repository", "Donor marked as ineligible until $nextEligibleDate")
            }
    }
    
    fun calculateDaysRemaining(nextEligibleDate: Timestamp): Int {
        val today = Date()
        val eligible = nextEligibleDate.toDate()
        val diffInMillis = eligible.time - today.time
        return (diffInMillis / (1000 * 60 * 60 * 24)).toInt()
    }
}
8.2 Real-Time Emergency Feed
Kotlin

// DonorViewModel.kt
class DonorViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val _emergencyRequests = MutableStateFlow<List<EmergencyRequest>>(emptyList())
    val emergencyRequests: StateFlow<List<EmergencyRequest>> = _emergencyRequests
    
    fun listenToEmergencies(bloodGroup: String, location: String) {
        firestore.collection("emergencyRequests")
            .whereEqualTo("bloodGroup", bloodGroup)
            .whereEqualTo("location", location)
            .whereEqualTo("status", "ACTIVE")
            .orderBy("postedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ViewModel", "Listen failed: $error")
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val requests = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(EmergencyRequest::class.java)?.copy(
                            requestId = doc.id
                        )
                    }
                    _emergencyRequests.value = requests
                }
            }
    }
}
8.3 FCM Notification Handler
Kotlin

// JeevaBinduMessagingService.kt
class JeevaBinduMessagingService : FirebaseMessagingService() {
    
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        // Extract data
        val requestId = remoteMessage.data["requestId"] ?: return
        val bloodGroup = remoteMessage.data["bloodGroup"] ?: ""
        val hospitalName = remoteMessage.data["hospitalName"] ?: ""
        val urgency = remoteMessage.data["urgency"] ?: "NORMAL"
        
        // Build notification
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("route", "emergency_detail")
            putExtra("requestId", requestId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )
        
        val soundUri = if (urgency == "CRITICAL") {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }
        
        val notification = NotificationCompat.Builder(this, "emergency_channel")
            .setContentTitle("$bloodGroup Needed Urgently")
            .setContentText("$hospitalName needs your help")
            .setSmallIcon(R.drawable.ic_blood_drop)
            .setSound(soundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(requestId.hashCode(), notification)
    }
    
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Save token to Firestore
        val userId = FirebaseAuth.getInstance().currentUser?.phoneNumber ?: return
        FirebaseFirestore.getInstance()
            .collection("donors")
            .document(userId)
            .update("fcmToken", token)
    }
}
9. FINAL DELIVERABLES
What This SOP Provides:
✅ Complete Screen Prompts - AI-ready descriptions for all 8 screens
✅ Navigation Flow Diagram - Visual + code representation of screen connectivity
✅ Firebase Backend Blueprint - Collections, security rules, cloud functions
✅ UI Component Library - Reusable Compose components with design tokens
✅ Development Roadmap - 20-day phase-by-phase checklist
✅ Testing Protocol - Test cases and success criteria
✅ Code Snippets - Critical implementation examples
How to Use This SOP with AI Agent:
Share entire README with AI agent
Request: "Build Screen 1 - Authentication using SCREEN_AUTH_001 prompt"
For each subsequent screen, reference the prompt ID
For navigation: "Implement the navigation graph from Section 3"
For backend: "Set up Firestore collections per Section 4.1 schema"
For testing: "Write tests for TEST CASE 1-5 from Section 7.1"
10. PROJECT SUCCESS CRITERIA SUMMARY
✅ Emergency alerts reach donors in ≤5 seconds
✅ 90-day eligibility calculation has zero errors
✅ Location-first matching filters work with 100% accuracy
✅ "I'm Coming" button prevents duplicate responses
✅ OTP verification blocks unauthorized posts
✅ Red used ONLY for emergencies, Green ONLY for "Ready to Donate"
✅ App functions in low-connectivity environments
✅ Donor privacy protected (phone numbers hidden by default)
✅ Firestore security rules prevent unauthorized data access
✅ FCM notification delivery rate >95%


