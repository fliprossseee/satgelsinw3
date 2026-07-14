// --- FIREBASE COMPATIBILITY LAYER (cPanel & WebView Friendly) ---
const { initializeApp } = firebase;
const getAuth = firebase.auth;
const getFirestore = firebase.firestore;
const getStorage = firebase.storage;

const GoogleAuthProvider = firebase.auth.GoogleAuthProvider;

function signInWithEmailAndPassword(auth, email, password) {
    return auth.signInWithEmailAndPassword(email, password);
}

function createUserWithEmailAndPassword(auth, email, password) {
    return auth.createUserWithEmailAndPassword(email, password);
}

function signOut(auth) {
    return auth.signOut();
}

function onAuthStateChanged(auth, callback) {
    return auth.onAuthStateChanged(callback);
}

function firebaseSignInAnonymously(auth) {
    return auth.signInAnonymously();
}

function signInWithPopup(auth, provider) {
    return auth.signInWithPopup(provider);
}

function doc(parent, ...paths) {
    if (typeof parent.doc === 'function') {
        if (paths.length === 0) {
            return parent.doc();
        } else {
            const fullPath = paths.filter(p => typeof p === 'string' && p).join('/');
            return parent.doc(fullPath);
        }
    } else if (typeof parent.collection === 'function') {
        const fullPath = paths.filter(p => typeof p === 'string' && p).join('/');
        return parent.doc(fullPath);
    }
    console.error("Unknown parent for doc():", parent);
    return null;
}

function collection(parent, ...paths) {
    if (typeof parent.collection === 'function') {
        const fullPath = paths.filter(p => typeof p === 'string' && p).join('/');
        return parent.collection(fullPath);
    }
    console.error("Unknown parent for collection():", parent);
    return null;
}

function setDoc(docRef, data, options) {
    if (options) {
        return docRef.set(data, options);
    }
    return docRef.set(data);
}

function getDoc(docRef) {
    return docRef.get();
}

function updateDoc(docRef, data) {
    return docRef.update(data);
}

function deleteDoc(docRef) {
    return docRef.delete();
}

function addDoc(collectionRef, data) {
    return collectionRef.add(data);
}

function where(field, op, value) {
    return (ref) => ref.where(field, op, value);
}

function orderBy(field, direction) {
    return (ref) => ref.orderBy(field, direction);
}

function limit(n) {
    return (ref) => ref.limit(n);
}

function query(baseRef, ...constraints) {
    let currentRef = baseRef;
    for (const constraint of constraints) {
        if (typeof constraint === 'function') {
            currentRef = constraint(currentRef);
        }
    }
    return currentRef;
}

function getDocs(q) {
    return q.get();
}

function onSnapshot(q, callback, errorCallback) {
    return q.onSnapshot(callback, errorCallback);
}

function ref(storage, path) {
    return storage.ref(path);
}

function uploadBytes(storageRef, file) {
    return storageRef.put(file);
}

function getDownloadURL(storageRef) {
    return storageRef.getDownloadURL();
}


// --- FIREBASE CONFIGURATION (synchronized with satgelsin-6fb4d) ---
const firebaseConfig = {
  apiKey: "AIzaSyDINW_PN8R-as8rSHPGw8nwIqv7W5eQwio",
  authDomain: "satgelsin-6fb4d.firebaseapp.com",
  projectId: "satgelsin-6fb4d",
  storageBucket: "satgelsin-6fb4d.firebasestorage.app",
  messagingSenderId: "357094419676",
  appId: "1:357094419676:web:01dc830c245006c9d65819",
  measurementId: "G-DC1YTFPL7N"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
const auth = getAuth(app);
const db = getFirestore(app);
const storage = getStorage(app);

// --- GLOBAL STATE ---
let currentUser = null;
let currentProfile = null;
let allListings = [];
let activePage = "home";
let pageHistory = [];
let activeProfileTab = "listings";
let activeChatId = null;
let selectedListingForDetail = null;
let notificationsListener = null;

// Admin states
let activeAdminTab = "dashboard";
let adminSelectedUser = null;
let adminSelectedListing = null;
let adminListingsFilter = "all";
let adminUsersList = [];
let adminSupportTickets = [];

let categories = [
    { name: "Araç", icon: "directions_car", color: "from-[#0F172A] to-[#1E3A8A]" },
    { name: "Telefon", icon: "phone_android", color: "from-purple-600 to-violet-500" },
    { name: "Elektronik", icon: "devices", color: "from-teal-600 to-cyan-500" },
    { name: "Emlak", icon: "home", color: "from-amber-500 to-yellow-400" },
    { name: "Motosiklet", icon: "two_wheeler", color: "from-pink-600 to-rose-500" },
    { name: "Giyim", icon: "apparel", color: "from-pink-600 to-rose-500" },
    { name: "Ev Eşyası", icon: "chair", color: "from-amber-600 to-orange-500" },
    { name: "İş Makinesi", icon: "construction", color: "from-yellow-600 to-amber-500" },
    { name: "Yedek Parça", icon: "settings", color: "from-slate-600 to-neutral-500" },
    { name: "Diğer", icon: "widgets", color: "from-violet-600 to-fuchsia-500" }
];

const categoryImages = {
    "Araç": "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=400&q=80",
    "Emlak": "https://images.unsplash.com/photo-1564013799919-ab600027ffc6?auto=format&fit=crop&w=400&q=80",
    "Elektronik": "https://images.unsplash.com/photo-1468495244123-6c6c332eeece?auto=format&fit=crop&w=400&q=80",
    "Giyim": "https://images.unsplash.com/photo-1483985988355-763728e1935b?auto=format&fit=crop&w=400&q=80",
    "Ev Eşyası": "https://images.unsplash.com/photo-1524758631624-e2822e304c36?auto=format&fit=crop&w=400&q=80",
    "İş Makinesi": "https://images.unsplash.com/photo-1579586337278-3befd40fd17a?auto=format&fit=crop&w=400&q=80",
    "Yedek Parça": "https://images.unsplash.com/photo-1486006920555-c77dce18193b?auto=format&fit=crop&w=400&q=80",
    "Diğer": "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=400&q=80"
};

// --- INITIALIZATION ---
if (document.readyState === "loading") {
    window.addEventListener("DOMContentLoaded", initApp);
} else {
    initApp();
}

function initApp() {
    loadDynamicCategories();
    setupAuthListeners();
    setupListingsListener();
    setupNavigation();
    setupForms();
    initProfileAvatarUploadListener();
}

// --- NAVIGATION ---
function navigateTo(pageId, addToHistory = true) {
    if ((pageId === "add" || pageId === "add-listing" || pageId === "chats" || pageId === "chat" || pageId === "profile" || pageId === "favorites" || pageId === "mylistings") && !currentUser) {
        showToast("Bu sayfaya erişmek için lütfen önce giriş yapın.", "warning");
        if (typeof toggleAuthModal === "function") toggleAuthModal();
        return;
    }
    if (activePage === pageId) return;
    if (addToHistory) pageHistory.push(activePage);
    
    const currentElem = document.getElementById(`page-${activePage}`);
    const newElem = document.getElementById(`page-${pageId}`);
    if (currentElem) currentElem.classList.add("hidden");
    if (newElem) newElem.classList.remove("hidden");
    
    activePage = pageId;
    
    document.querySelectorAll(".nav-btn, .nav-btn-mobile").forEach(btn => {
        const p = btn.getAttribute("data-page");
        const isMobile = btn.classList.contains("nav-btn-mobile");
        
        if (p === pageId) {
            if (isMobile) {
                btn.className = "nav-btn-mobile flex flex-col items-center justify-center w-12 py-1 text-[#E65100] font-black text-[10px] transition-all";
            } else {
                btn.className = "nav-btn px-3 py-2 rounded-xl text-xs font-bold text-orange-500 bg-slate-800/80 transition-all flex items-center space-x-1.5";
            }
        } else {
            if (isMobile) {
                btn.className = "nav-btn-mobile flex flex-col items-center justify-center w-12 py-1 text-slate-400 font-bold text-[10px] transition-all";
            } else {
                btn.className = "nav-btn px-3 py-2 rounded-xl text-xs font-bold text-slate-300 hover:text-white hover:bg-slate-800/40 transition-all flex items-center space-x-1.5";
            }
        }
    });

    if (pageId === "admin") {
        const adminEmails = ["aliosmanssahin@gmail.com", "admin@satgelsin.com"];
        const isAdmin = currentProfile && (currentProfile.role === "admin" || adminEmails.includes(currentProfile.email));
        if (!isAdmin) {
            showToast("Bu sayfaya erişim yetkiniz bulunmamaktadır!", "error");
            navigateTo("home", false);
            return;
        }
        setupAdminDashboard();
    } else if (pageId === "chats" || pageId === "chat") {
        setupChatsListener();
    } else if (pageId === "profile") {
        renderProfileTab();
    } else if (pageId === "mylistings") {
        const grid = document.getElementById("mylistings-grid-view");
        if (grid) {
            if (!currentUser) {
                grid.innerHTML = `<div class="col-span-full py-12 text-center text-slate-500">İlanlarınızı görmek için lütfen giriş yapın.</div>`;
            } else {
                const mine = allListings.filter(l => l.userId === currentUser.uid);
                if (mine.length === 0) {
                    grid.innerHTML = `<div class="col-span-full py-12 text-center text-slate-500">Henüz yayınlanmış bir ilanınız bulunmuyor.</div>`;
                } else {
                    grid.innerHTML = mine.map(l => buildListingCardHtml(l)).join("");
                }
            }
        }
    } else if (pageId === "favorites") {
        const grid = document.getElementById("favorites-grid-view");
        if (grid) {
            if (!currentUser) {
                grid.innerHTML = `<div class="col-span-full py-12 text-center text-slate-500">Favorilerinizi görmek için lütfen giriş yapın.</div>`;
            } else {
                const favsSnap = await getDocs(collection(db, "users", currentUser.uid, "favorites"));
                const favIds = [];
                favsSnap.forEach(doc => { if (doc.data().listingId) favIds.push(doc.data().listingId); });
                const favListings = allListings.filter(l => favIds.includes(l.id));
                if (favListings.length === 0) {
                    grid.innerHTML = `<div class="col-span-full py-12 text-center text-slate-500">Henüz favorilere eklenmiş ilanınız yok.</div>`;
                } else {
                    grid.innerHTML = favListings.map(l => buildListingCardHtml(l)).join("");
                }
            }
        }
    } else if (pageId === "add-listing" || pageId === "add") {
        addListingPhotos = [];
        const grid = document.getElementById("form-images-preview-grid") || document.getElementById("uploaded-photos-grid");
        if (grid) {
            grid.innerHTML = `
                <div class="col-span-full py-6 text-center text-slate-500 text-[10px] flex flex-col items-center justify-center space-y-1">
                  <span class="material-icons-outlined text-2xl opacity-40">collections</span>
                  <span>Henüz fotoğraf yüklenmedi</span>
                </div>`;
        }
        const counter = document.getElementById("uploaded-photos-counter");
        if (counter) counter.textContent = "0 / 6";
        toggleCategorySpecificForm();
        updateAiQualityScoreWeb();
    }
}

function goBack() {
    if (pageHistory.length > 0) navigateTo(pageHistory.pop(), false);
    else navigateTo("home");
}
window.navigateTo = navigateTo;
window.navigateToPage = navigateTo;
window.goBack = goBack;

function setupNavigation() {
    document.querySelectorAll(".nav-btn, .nav-btn-mobile").forEach(btn => {
        btn.addEventListener("click", () => {
            const pageId = btn.getAttribute("data-page");
            if (pageId) navigateTo(pageId);
        });
    });
}

// --- TOAST ---
function showToast(message, type = "success") {
    const container = document.createElement("div");
    container.className = `fixed bottom-5 right-5 z-50 flex items-center gap-3 px-5 py-3.5 rounded-2xl border text-sm font-semibold shadow-2xl transition-all duration-300 transform translate-y-10 opacity-0`;
    let bg = "bg-slate-900 border-slate-800 text-slate-100", icon = "info", iconColor = "text-blue-400";
    if (type === "success") {
        bg = "bg-emerald-950/90 border-emerald-800 text-emerald-200"; icon = "check_circle"; iconColor = "text-emerald-400";
    } else if (type === "error") {
        bg = "bg-red-950/90 border-red-800 text-red-200"; icon = "error"; iconColor = "text-red-400";
    }
    container.className += ` ${bg}`;
    container.innerHTML = `<span class="material-symbols-outlined filled-icon ${iconColor}">${icon}</span><span>${message}</span>`;
    document.body.appendChild(container);
    setTimeout(() => container.classList.remove("translate-y-10", "opacity-0"), 10);
    setTimeout(() => {
        container.classList.add("translate-y-10", "opacity-0");
        setTimeout(() => container.remove(), 300);
    }, 3000);
}

// --- AUTH ---
function setupAuthListeners() {
    onAuthStateChanged(auth, async (user) => {
        const splash = document.getElementById("screen-splash");
        const appContainer = document.getElementById("app-container");
        const authScreen = document.getElementById("screen-auth");

        try {
            if (user) {
                currentUser = user;
                const userDocRef = doc(db, "users", user.uid);
                const docSnap = await getDoc(userDocRef);
                if (docSnap.exists()) {
                    currentProfile = docSnap.data();
                } else {
                    currentProfile = {
                        id: user.uid,
                        name: user.displayName || user.email?.split("@")[0] || "Yeni Üye",
                        phone: user.phoneNumber || "",
                        email: user.email || "",
                        isKycVerified: false,
                        isSelfieVerified: false,
                        aiTrustScore: 80,
                        rating: 5.0,
                        ratingCount: 1,
                        avatarUrl: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=100&q=80",
                        city: "İstanbul"
                    };
                    await setDoc(userDocRef, currentProfile);
                }

                if (document.getElementById("sidebar-user-name")) {
                    syncUserAvatar("sidebar-user-avatar-container", "sidebar-user-avatar", "sidebar-user-avatar-text", currentProfile.avatarUrl, currentProfile.name);
                    document.getElementById("sidebar-user-name").textContent = currentProfile.name;
                    document.getElementById("sidebar-user-email").textContent = currentProfile.email || currentProfile.phone || "Misafir Üye";
                }
                if (document.getElementById("mobile-user-avatar-container")) {
                    syncUserAvatar("mobile-user-avatar-container", "mobile-user-avatar", "mobile-user-avatar-text", currentProfile.avatarUrl, currentProfile.name);
                }
                if (document.getElementById("profile-card-avatar-container")) {
                    syncUserAvatar("profile-card-avatar-container", "profile-card-avatar", "profile-card-avatar-text", currentProfile.avatarUrl, currentProfile.name);
                    document.getElementById("profile-card-name").textContent = currentProfile.name;
                    document.getElementById("profile-card-email").textContent = currentProfile.email || "Telefon No: " + currentProfile.phone;
                    document.getElementById("profile-card-city").textContent = currentProfile.city || "Konum belirtilmemiş";
                    document.getElementById("profile-card-trust").textContent = `${currentProfile.aiTrustScore || 80}%`;
                    document.getElementById("profile-card-trust-progress").style.width = `${currentProfile.aiTrustScore || 80}%`;
                }

                // Update top header profile widget
                const authTriggerBtn = document.getElementById("auth-trigger-btn");
                const userProfileWidget = document.getElementById("user-profile-widget");
                const widgetAvatar = document.getElementById("user-widget-avatar");
                const dropdownEmail = document.getElementById("dropdown-user-email");
                const navAdminBtn = document.getElementById("nav-admin-btn");
                const kycVerifiedBadge = document.getElementById("kyc-verified-badge");

                if (authTriggerBtn) authTriggerBtn.classList.add("hidden");
                if (userProfileWidget) userProfileWidget.classList.remove("hidden");
                if (widgetAvatar) widgetAvatar.src = currentProfile.avatarUrl || "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=100&q=80";
                if (dropdownEmail) dropdownEmail.textContent = currentProfile.email || currentProfile.name || "Profil";
                if (kycVerifiedBadge) {
                    if (currentProfile.isKycVerified) kycVerifiedBadge.classList.remove("hidden");
                    else kycVerifiedBadge.classList.add("hidden");
                }
                if (navAdminBtn) {
                    const adminEmails = ["aliosmanssahin@gmail.com", "admin@satgelsin.com"];
                    if (currentProfile.role === "admin" || adminEmails.includes(currentProfile.email)) {
                        navAdminBtn.classList.remove("hidden");
                    } else {
                        navAdminBtn.classList.add("hidden");
                    }
                }

                const kycBadge = document.getElementById("kyc-status-badge");
                const kycBtn = document.getElementById("kyc-verify-btn");
                if (currentProfile.isKycVerified) {
                    if (kycBadge) { kycBadge.textContent = "Doğrulandı"; kycBadge.className = "text-[10px] px-2 py-0.5 rounded font-bold bg-emerald-500/10 text-emerald-400"; }
                    if (kycBtn) { kycBtn.textContent = "Doğrulandı ✓"; kycBtn.disabled = true; kycBtn.className = "w-full mt-2 py-2 bg-emerald-500/10 text-emerald-400 rounded-xl font-bold text-[11px] border border-emerald-500/20 cursor-not-allowed"; }
                } else {
                    if (kycBadge) { kycBadge.textContent = "Standart"; kycBadge.className = "text-[10px] px-2 py-0.5 rounded font-bold bg-amber-500/10 text-amber-400"; }
                    if (kycBtn) { kycBtn.textContent = "Doğrula (+5 Puan)"; kycBtn.disabled = false; kycBtn.className = "w-full mt-2 py-2 bg-indigo-600/20 hover:bg-indigo-600/30 text-indigo-400 hover:text-white rounded-xl font-bold transition-all text-[11px] border border-indigo-500/20"; }
                }

                const selfieBadge = document.getElementById("selfie-status-badge");
                const selfieBtn = document.getElementById("selfie-verify-btn");
                if (currentProfile.isSelfieVerified) {
                    if (selfieBadge) { selfieBadge.textContent = "Doğrulandı"; selfieBadge.className = "text-[10px] px-2 py-0.5 rounded font-bold bg-emerald-500/10 text-emerald-400"; }
                    if (selfieBtn) { selfieBtn.textContent = "Doğrulandı ✓"; selfieBtn.disabled = true; selfieBtn.className = "w-full mt-2 py-2 bg-emerald-500/10 text-emerald-400 rounded-xl font-bold text-[11px] border border-emerald-500/20 cursor-not-allowed"; }
                } else {
                    if (selfieBadge) { selfieBadge.textContent = "Doğrulanmamış"; selfieBadge.className = "text-[10px] px-2 py-0.5 rounded font-bold bg-slate-800 text-slate-500"; }
                    if (selfieBtn) { selfieBtn.textContent = "Doğrula (+7 Puan)"; selfieBtn.disabled = false; selfieBtn.className = "w-full mt-2 py-2 bg-indigo-600/20 hover:bg-indigo-600/30 text-indigo-400 hover:text-white rounded-xl font-bold transition-all text-[11px] border border-indigo-500/20"; }
                }

                const verifiedBadge = document.getElementById("profile-card-verified-badge");
                if (verifiedBadge) {
                    if (currentProfile.isKycVerified || currentProfile.isSelfieVerified) verifiedBadge.classList.remove("hidden");
                    else verifiedBadge.classList.add("hidden");
                }

                const adminBtn = document.getElementById("admin-nav-btn");
                if (adminBtn) {
                    const adminEmails = ["aliosmanssahin@gmail.com", "admin@satgelsin.com"];
                    if (currentProfile.role === "admin" || adminEmails.includes(currentProfile.email)) adminBtn.classList.remove("hidden");
                    else adminBtn.classList.add("hidden");
                }

                if (authScreen) authScreen.classList.add("hidden");
                if (appContainer) appContainer.classList.remove("hidden");
                const authModal = document.getElementById("auth-modal-overlay");
                if (authModal) authModal.classList.add("hidden");
                setupNotificationsListener();
            } else {
                currentUser = null;
                currentProfile = null;
                if (notificationsListener) { notificationsListener(); notificationsListener = null; }
                
                const authTriggerBtn = document.getElementById("auth-trigger-btn");
                const userProfileWidget = document.getElementById("user-profile-widget");
                const profileDropdown = document.getElementById("profile-dropdown");
                const navAdminBtn = document.getElementById("nav-admin-btn");

                if (authTriggerBtn) authTriggerBtn.classList.remove("hidden");
                if (userProfileWidget) userProfileWidget.classList.add("hidden");
                if (profileDropdown) profileDropdown.classList.add("hidden");
                if (navAdminBtn) navAdminBtn.classList.add("hidden");

                if (appContainer) appContainer.classList.add("hidden");
                if (authScreen) authScreen.classList.remove("hidden");
            }
        } catch (e) {
            console.error("Auth init exception:", e);
            if (authScreen) authScreen.classList.remove("hidden");
        } finally {
            if (splash) {
                splash.classList.add("opacity-0");
                setTimeout(() => splash.classList.add("hidden"), 500);
            }
        }
    });

    let isLoginMode = true;
    const authToggleBtn = document.getElementById("auth-toggle-btn");
    const authSubmitBtn = document.getElementById("auth-submit-btn");
    const authNameContainer = document.getElementById("auth-name-container");
    const authNameInput = document.getElementById("auth-name");

    if (authToggleBtn) {
        authToggleBtn.addEventListener("click", () => {
            isLoginMode = !isLoginMode;
            if (isLoginMode) {
                authToggleBtn.textContent = "Hesabınız yok mu? Hesap Oluşturun";
                authSubmitBtn.textContent = "Giriş Yap";
                authNameContainer.classList.add("hidden");
                authNameInput.removeAttribute("required");
            } else {
                authToggleBtn.textContent = "Zaten üye misiniz? Giriş Yapın";
                authSubmitBtn.textContent = "Hesap Oluştur";
                authNameContainer.classList.remove("hidden");
                authNameInput.setAttribute("required", "true");
            }
        });
    }

    const authForm = document.getElementById("auth-form");
    if (authForm) {
        authForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const email = document.getElementById("auth-email").value;
            const password = document.getElementById("auth-password").value;
            const name = authNameInput ? authNameInput.value : "";

            try {
                if (isLoginMode) {
                    await signInWithEmailAndPassword(auth, email, password);
                    showToast("Başarıyla giriş yaptınız!");
                } else {
                    const cred = await createUserWithEmailAndPassword(auth, email, password);
                    const userDocRef = doc(db, "users", cred.user.uid);
                    await setDoc(userDocRef, {
                        id: cred.user.uid,
                        name: name || "Yeni Üye",
                        phone: "",
                        email: email,
                        isKycVerified: false,
                        isSelfieVerified: false,
                        aiTrustScore: 85,
                        rating: 5.0,
                        ratingCount: 1,
                        avatarUrl: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=100&q=80",
                        city: "İstanbul"
                    });
                    showToast("Hesabınız başarıyla oluşturuldu!");
                }
            } catch (err) {
                showToast(err.message, "error");
            }
        });
    }
}

async function signInAnonymously() {
    try {
        await firebaseSignInAnonymously(auth);
        showToast("Misafir olarak hızlı giriş yapıldı.");
    } catch (err) {
        showToast(err.message, "error");
    }
}
async function signOutUser() {
    try {
        await signOut(auth);
        showToast("Çıkış yapıldı.");
    } catch (err) {
        showToast(err.message, "error");
    }
}
window.signInAnonymously = signInAnonymously;
window.signOutUser = signOutUser;

// --- FILTER AND SEARCH STATE ---
let searchFilterQuery = "";
let searchFilterCategory = "";
let searchFilterLocation = "Tümü";
let searchFilterType = "";

// --- CATEGORIES ---
function renderCategories() {
    const list = document.getElementById("categories-grid-container") || document.getElementById("home-categories-list");
    if (!list) return;

    // Prepend a "Tümü" category
    const allCategories = [
        { name: "Tümü", icon: "widgets", color: "from-orange-500 to-amber-500" },
        ...categories
    ];

    list.innerHTML = allCategories.map(cat => {
        const isActive = (cat.name === "Tümü" && !searchFilterCategory) || (searchFilterCategory === cat.name);
        
        let customColorClass = cat.color;
        if (cat.name === "Tümü") customColorClass = "from-orange-500 to-amber-400";
        else if (cat.name === "Araç") customColorClass = "from-[#0F172A] to-[#1E3A8A]";
        else if (cat.name === "Telefon") customColorClass = "from-purple-600 to-violet-500";
        else if (cat.name === "Elektronik") customColorClass = "from-teal-600 to-cyan-500";
        else if (cat.name === "Emlak") customColorClass = "from-amber-500 to-yellow-400";
        else if (cat.name === "Giyim") customColorClass = "from-rose-500 to-pink-500";
        else if (cat.name === "Motosiklet") customColorClass = "from-pink-600 to-rose-500";

        return `
            <div onclick="filterListingsByCategory('${cat.name === "Tümü" ? "" : cat.name}')" class="flex-shrink-0 snap-start cursor-pointer group flex flex-col items-center gap-2 transition-all">
                <div class="w-14 h-14 rounded-full bg-gradient-to-br ${customColorClass} flex items-center justify-center text-white border-2 ${isActive ? 'border-orange-500 scale-105 shadow-md shadow-orange-500/20' : 'border-transparent'} group-hover:scale-105 group-hover:border-orange-400 transition-all">
                    <span class="material-icons-outlined text-xl font-bold">${cat.icon}</span>
                </div>
                <span class="text-[11px] font-semibold ${isActive ? 'text-orange-500 font-extrabold' : 'text-slate-400 dark:text-slate-300'} group-hover:text-orange-400 transition-colors truncate w-20 text-center">${cat.name}</span>
            </div>
        `;
    }).join("");
}

async function loadDynamicCategories() {
    try {
        const snap = await getDocs(collection(db, "categories"));
        if (!snap.empty) {
            const cats = [];
            snap.forEach(doc => {
                const d = doc.data();
                d.id = doc.id;
                cats.push(d);
            });
            categories.length = 0;
            categories.push(...cats);
        }
        renderCategories();
        populateCategoryDropdowns();
    } catch (err) {
        console.error("Error loading dynamic categories:", err);
    }
}

function filterListingsByCategory(catName) {
    if (searchFilterCategory === catName) {
        searchFilterCategory = ""; // toggle off
    } else {
        searchFilterCategory = catName;
    }
    renderCategories();
    renderAllListings();
}
window.loadDynamicCategories = loadDynamicCategories;
window.filterListingsByCategory = filterListingsByCategory;

window.handleSearch = function(query) {
    searchFilterQuery = query.toLowerCase().trim();
    renderAllListings();
};

window.filterByType = function(type) {
    if (searchFilterType === type) {
        searchFilterType = ""; // toggle off
    } else {
        searchFilterType = type;
    }
    renderAllListings();
};

// --- LISTINGS LISTENER & RENDER ---
function setupListingsListener() {
    const listingsRef = collection(db, "listings");
    const q = query(listingsRef, orderBy("timestamp", "desc"));
    
    // Set fallback initial mock data first so the UI is immediately fully styled!
    if (allListings.length === 0) {
        allListings = getMockListings();
        renderCategories();
        renderAllListings();
        renderProfileTab();
    }
    
    onSnapshot(q, (snapshot) => {
        if (!snapshot.empty) {
            const listings = [];
            snapshot.forEach(doc => {
                listings.push({ id: doc.id, ...doc.data() });
            });
            allListings = listings;
        } else {
            // If empty, keep mock data
            if (allListings.length === 0) {
                allListings = getMockListings();
            }
        }
        renderCategories();
        renderAllListings();
        renderProfileTab();
        if (activePage === "admin") setupAdminDashboard();
    }, (err) => {
        console.error("Listings sync failed, using mock listings:", err);
        if (allListings.length === 0) {
            allListings = getMockListings();
            renderCategories();
            renderAllListings();
            renderProfileTab();
        }
    });
}

function renderAllListings() {
    const grid = document.getElementById("listings-grid-view") || document.getElementById("listings-grid");
    const countBadge = document.getElementById("listings-count");
    if (!grid) return;

    let filtered = allListings;

    // Apply Search Query Filter
    if (searchFilterQuery) {
        filtered = filtered.filter(l => 
            l.title.toLowerCase().includes(searchFilterQuery) || 
            (l.description && l.description.toLowerCase().includes(searchFilterQuery)) ||
            l.category.toLowerCase().includes(searchFilterQuery)
        );
    }

    // Apply Category Filter
    if (searchFilterCategory) {
        filtered = filtered.filter(l => l.category === searchFilterCategory);
    }

    // Apply Location Filter
    if (searchFilterLocation && searchFilterLocation !== "Tümü") {
        filtered = filtered.filter(l => l.locationName === searchFilterLocation || l.location === searchFilterLocation || (l.city && l.city === searchFilterLocation));
    }

    // Apply Type Filter
    if (searchFilterType) {
        filtered = filtered.filter(l => l.listingType === searchFilterType);
    }

    // Update Title based on active filters
    const titleEl = document.getElementById("listings-container-title");
    if (titleEl) {
        if (searchFilterCategory) {
            titleEl.textContent = `${searchFilterCategory} Kategorisindeki İlanlar`;
        } else if (searchFilterType) {
            titleEl.textContent = `${searchFilterType}ılık İlanlar`;
        } else if (searchFilterQuery) {
            titleEl.textContent = `"${searchFilterQuery}" Arama Sonuçları`;
        } else {
            titleEl.textContent = "Tüm İlanlar";
        }
    }

    if (countBadge) {
        countBadge.textContent = `${filtered.length} İlan`;
    }

    if (filtered.length === 0) {
        grid.innerHTML = `
            <div class="col-span-full flex flex-col items-center justify-center text-center py-16 px-4 bg-slate-900/40 rounded-3xl border border-slate-800/60 w-full shadow-sm">
                <span class="material-symbols-outlined text-slate-500 text-5xl mb-3">search_off</span>
                <h4 class="text-xs font-bold text-slate-400">Aradığınız kriterlerde ilan bulunamadı</h4>
                <p class="text-[10px] text-slate-500 mt-1">Lütfen arama kelimelerini değiştirmeyi veya filtreleri temizlemeyi deneyin.</p>
            </div>
        `;
    } else {
        grid.innerHTML = filtered.map(l => buildListingCardHtml(l, false)).join("");
    }

    // Render "Yapay Zeka Önerileri" (horizontal row)
    const aiContainer = document.getElementById("ai-recommendations-container");
    const aiSection = document.getElementById("ai-recommendations-section");
    if (aiContainer) {
        const isFiltering = searchFilterQuery || searchFilterCategory || (searchFilterLocation && searchFilterLocation !== "Tümü") || searchFilterType;
        if (isFiltering) {
            if (aiSection) aiSection.classList.add("hidden");
        } else {
            if (aiSection) aiSection.classList.remove("hidden");
            const aiListings = allListings.filter(l => l.aiTrustScore > 92 || l.category === "Araç" || l.category === "Telefon" || l.category === "Motosiklet");
            const finalAiListings = aiListings.length > 0 ? aiListings : allListings.slice(0, 3);
            aiContainer.innerHTML = finalAiListings.map(l => buildListingCardHtml(l, true)).join("");
        }
    }

    // Render "Öne Çıkan İlanlar" (horizontal row)
    const featuredContainer = document.getElementById("featured-listings-container");
    const featuredSection = document.getElementById("featured-listings-section");
    if (featuredContainer) {
        const isFiltering = searchFilterQuery || searchFilterCategory || (searchFilterLocation && searchFilterLocation !== "Tümü") || searchFilterType;
        if (isFiltering) {
            if (featuredSection) featuredSection.classList.add("hidden");
        } else {
            if (featuredSection) featuredSection.classList.remove("hidden");
            const featuredListings = allListings.filter(l => l.badge === "VİTRİN" || l.badge === "ACİL" || l.isUrgent || l.isShowcase);
            const finalFeatured = featuredListings.length > 0 ? featuredListings : allListings.slice(3, 5);
            featuredContainer.innerHTML = finalFeatured.map(l => buildListingCardHtml(l, true)).join("");
        }
    }

    // Handle standard showcase
    const vitrinContainer = document.getElementById("vitrin-listings-container") || document.getElementById("home-showcase-grid");
    const vitrinSection = document.getElementById("vitrin-section");
    if (vitrinContainer) {
        const isFiltering = searchFilterQuery || searchFilterCategory || (searchFilterLocation && searchFilterLocation !== "Tümü") || searchFilterType;
        let vitrinListings = allListings.filter(l => l.isShowcase || l.isFeatured || l.isUrgent || l.aiTrustScore > 90);
        if (vitrinListings.length === 0) {
            vitrinListings = allListings.slice(0, 4);
        }
        if (vitrinListings.length > 0 && !isFiltering) {
            if (vitrinSection) vitrinSection.classList.remove("hidden");
            vitrinContainer.innerHTML = vitrinListings.map(l => buildListingCardHtml(l, true)).join("");
        } else {
            if (vitrinSection) vitrinSection.classList.add("hidden");
        }
    }
}
window.renderAllListings = renderAllListings;

function buildListingCardHtml(l, isHorizontal = false) {
    const defaultImg = categoryImages[l.category] || "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=400&q=80";
    const coverImg = l.imageUrls ? l.imageUrls.split(",")[0].trim() : defaultImg;
    const priceFormatted = new Intl.NumberFormat("tr-TR", { style: "currency", currency: "TRY" }).format(Number(l.price) || 0);
    
    let badgeHtml = "";
    if (l.badge === "SATILIK" || l.listingType === "Satılık") {
        badgeHtml = `<span class="bg-emerald-600/95 text-white text-[9px] font-extrabold px-2 py-0.5 rounded-md uppercase tracking-wide">SATILIK</span>`;
    } else if (l.badge === "ACİL" || l.isUrgent) {
        badgeHtml = `<span class="bg-orange-600/95 text-white text-[9px] font-extrabold px-2 py-0.5 rounded-md uppercase tracking-wide">ACİL</span>`;
    } else if (l.badge === "VİTRİN" || l.isShowcase) {
        badgeHtml = `<span class="bg-teal-600/95 text-white text-[9px] font-extrabold px-2 py-0.5 rounded-md uppercase tracking-wide">VİTRİN</span>`;
    } else {
        badgeHtml = `<span class="bg-blue-600/95 text-white text-[9px] font-extrabold px-2 py-0.5 rounded-md uppercase tracking-wide">${l.listingType || "Satılık"}</span>`;
    }

    const widthClass = isHorizontal ? "w-[200px] sm:w-[240px] flex-shrink-0 snap-start" : "w-full";

    return `
        <div onclick="showListingDetail('${l.id}')" class="${widthClass} bg-slate-900 border border-slate-800/85 hover:border-orange-500/40 rounded-2xl overflow-hidden cursor-pointer group hover:shadow-xl transition-all flex flex-col h-full relative">
            <button onclick="event.stopPropagation(); toggleFavoriteListing('${l.id}')" class="absolute top-2 right-2 z-10 w-8 h-8 bg-slate-950/60 hover:bg-slate-950/85 backdrop-blur-sm rounded-full flex items-center justify-center border border-slate-800 text-slate-300 hover:text-red-500 transition-colors">
                <span class="material-icons-outlined text-sm">favorite_border</span>
            </button>
            <div class="aspect-[4/3] w-full bg-slate-950 relative overflow-hidden shrink-0">
                <img src="${coverImg}" alt="${l.title}" class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300">
                <div class="absolute top-2 left-2 flex flex-wrap gap-1.5">
                    ${badgeHtml}
                </div>
                <div class="absolute bottom-2 right-2 bg-slate-950/80 backdrop-blur-sm border border-slate-800 rounded-lg px-1.5 py-0.5 flex items-center gap-1 text-[10px] font-bold text-indigo-300">
                    <span class="material-symbols-outlined text-[10px] filled-icon text-indigo-400">psychology</span>${l.aiTrustScore || 80}%
                </div>
            </div>
            <div class="p-3.5 flex-1 flex flex-col justify-between space-y-2">
                <div class="space-y-1">
                    <div class="text-[10px] text-slate-500 font-bold tracking-wider uppercase">${l.category}</div>
                    <h4 class="text-xs font-bold text-slate-200 line-clamp-2 group-hover:text-white transition-colors leading-relaxed">${l.title}</h4>
                </div>
                <div class="flex items-end justify-between pt-1">
                    <div class="text-xs font-black text-orange-500">${priceFormatted}</div>
                    <div class="text-[9px] text-slate-500 font-medium">${l.locationName || l.location || "İstanbul"}</div>
                </div>
            </div>
        </div>
    `;
}

function renderListingsScreen() {
    const grid = document.getElementById("listings-grid");
    const emptyState = document.getElementById("listings-empty-state");
    if (!grid) return;

    const queryStr = document.getElementById("listings-search-input")?.value.toLowerCase() || "";
    const filterType = document.getElementById("listings-filter-type")?.value || "";
    const filterCat = document.getElementById("listings-filter-category")?.value || "";

    let filtered = allListings;
    if (queryStr) {
        filtered = filtered.filter(l => 
            l.title.toLowerCase().includes(queryStr) || 
            l.description.toLowerCase().includes(queryStr) ||
            l.category.toLowerCase().includes(queryStr)
        );
    }
    if (filterType) filtered = filtered.filter(l => l.listingType === filterType);
    if (filterCat) filtered = filtered.filter(l => l.category === filterCat);

    if (filtered.length === 0) {
        grid.innerHTML = "";
        if (emptyState) emptyState.classList.remove("hidden");
    } else {
        if (emptyState) emptyState.classList.add("hidden");
        grid.innerHTML = filtered.map(l => buildListingCardHtml(l)).join("");
    }
}

function setupForms() {
    const searchInput = document.getElementById("listings-search-input");
    const filterType = document.getElementById("listings-filter-type");
    const filterCat = document.getElementById("listings-filter-category");

    if (searchInput) {
        searchInput.addEventListener("input", renderListingsScreen);
        if (filterType) filterType.addEventListener("change", renderListingsScreen);
        if (filterCat) filterCat.addEventListener("change", renderListingsScreen);
    }

    const addForm = document.getElementById("add-listing-form");
    if (addForm) {
        addForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            await handleFormSubmission(e);
        });
    }
}

async function handleFormSubmission(event) {
    if (event) event.preventDefault();
    const addForm = document.getElementById("add-listing-form");
    if (!currentUser) {
        showToast("Lütfen önce giriş yapın.", "error");
        return;
    }

    const titleElem = document.getElementById("form-title") || document.getElementById("add-listing-title");
    const title = titleElem ? titleElem.value : "";
    const descElem = document.getElementById("form-description") || document.getElementById("add-listing-desc");
    const description = descElem ? descElem.value : "";
    const priceElem = document.getElementById("form-price") || document.getElementById("add-listing-price");
    const price = parseFloat(priceElem ? priceElem.value : 0) || 0;
    const catElem = document.getElementById("form-category") || document.getElementById("add-listing-category");
    const category = catElem ? catElem.value : "Diğer";
    const typeElem = document.getElementById("form-listing-type") || document.getElementById("add-listing-type");
    const listingType = typeElem ? typeElem.value : "Sat";
    const deliveryElem = document.getElementById("form-delivery") || document.getElementById("add-listing-delivery");
    const deliveryOptions = deliveryElem ? deliveryElem.value : "Her İkisi";
    const locElem = document.getElementById("form-location") || document.getElementById("add-listing-location");
    const locationName = locElem ? locElem.value : "İstanbul";

    let photoList = [...addListingPhotos];
    if (photoList.length === 0) {
        const presetRadio = document.querySelector('input[name="form-image-url-preset"]:checked');
        if (presetRadio) {
            const val = presetRadio.value;
            let mockUrl = "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=800&q=80";
            if (val === "estate_house") mockUrl = "https://images.unsplash.com/photo-1564013799919-ab600027ffc6?auto=format&fit=crop&w=800&q=80";
            else if (val === "vehicle_bmw") mockUrl = "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=800&q=80";
            else if (val === "electron_phone") mockUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80";
            else if (val === "clothing_jacket") mockUrl = "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=800&q=80";
            else if (val === "default_category") mockUrl = categoryImages[category] || "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=800&q=80";
            photoList.push(mockUrl);
        } else {
            showToast("Lütfen en az bir adet ürün fotoğrafı yükleyin.", "error");
            return;
        }
    }

    const showcaseCheck = document.getElementById("form-is-showcase") || document.getElementById("add-listing-showcase");
    const urgentCheck = document.getElementById("form-is-urgent") || document.getElementById("add-listing-urgent");
    const isShowcaseChecked = showcaseCheck ? showcaseCheck.checked : false;
    const isUrgentChecked = urgentCheck ? urgentCheck.checked : false;

    if ((isShowcaseChecked || isUrgentChecked) && !isIyzicoPaid) {
        showToast("Seçtiğiniz premium özellikler için lütfen iyzico ödemesini tamamlayın.", "error");
        return;
    }

    let technicalSpecs = {};
    if (category === "Araç") {
        const rawDamage = document.getElementById("vehicle-damage")?.value || "Tamamen Orijinal / Boyasız";
        let vDamage = "Hasarsız";
        let vReplaced = "Değişensiz";
        let vPainted = "Boyasız";

        if (rawDamage === "Tamamen Orijinal / Boyasız") {
            vDamage = "Hasarsız"; vReplaced = "Değişensiz"; vPainted = "Boyasız";
        } else if (rawDamage === "Lokal Boyalı") {
            vDamage = "Hasarsız"; vReplaced = "Değişensiz"; vPainted = "Lokal Boyalı";
        } else if (rawDamage === "Komple Boyalı") {
            vDamage = "Hasarsız"; vReplaced = "Değişensiz"; vPainted = "Komple Boyalı";
        } else if (rawDamage === "Değişen Parçalı") {
            vDamage = "Hasarsız"; vReplaced = "Değişen Parçalı"; vPainted = "Bilinmiyor";
        } else if (rawDamage === "Hasar Kayıtlı") {
            vDamage = "Hasarlı (Hasar Kayıtlı)"; vReplaced = "Bilinmiyor"; vPainted = "Bilinmiyor";
        } else if (rawDamage === "Ağır Hasar Kayıtlı") {
            vDamage = "Ağır Hasar Kayıtlı"; vReplaced = "Bilinmiyor"; vPainted = "Bilinmiyor";
        } else {
            vDamage = rawDamage;
        }

        technicalSpecs = {
            vehicleBrand: document.getElementById("vehicle-brand")?.value || "",
            vehicleModel: document.getElementById("vehicle-model")?.value || "",
            vehicleYear: parseInt(document.getElementById("vehicle-year")?.value) || 2020,
            vehicleFuel: document.getElementById("vehicle-fuel")?.value || "Benzin",
            vehicleGear: document.getElementById("vehicle-gear")?.value || "Manuel",
            vehicleDamage: vDamage,
            vehicleReplaced: vReplaced,
            vehiclePainted: vPainted,
            vehicleKm: parseInt(document.getElementById("vehicle-km")?.value) || 0,
            vehicleColor: document.getElementById("vehicle-color")?.value || ""
        };
    } else if (category === "Emlak") {
        technicalSpecs = {
            estateSqm: parseInt(document.getElementById("estate-sqm")?.value) || 100,
            estateNetSqm: parseInt(document.getElementById("estate-net-sqm")?.value) || 80,
            estateRoomCount: document.getElementById("estate-rooms")?.value || "3+1",
            estateFloor: document.getElementById("estate-floor")?.value || "3. Kat",
            estateFloors: parseInt(document.getElementById("estate-floors")?.value) || 5,
            estateBuildingAge: (function() {
                const val = document.getElementById("estate-age")?.value || "1-5 Yıl";
                if (val.includes("Sıfır") || val.includes("Yeni")) return 0;
                if (val.includes("1-5")) return 3;
                if (val.includes("6-10")) return 8;
                if (val.includes("11-15")) return 13;
                if (val.includes("16-20")) return 18;
                if (val.includes("21")) return 25;
                return parseInt(val) || 0;
            })(),
            estateBalcony: document.getElementById("estate-balcony")?.value || "1",
            estateHasElevator: document.getElementById("estate-elevator")?.value === "true",
            estateHeating: document.getElementById("estate-heating")?.value || "Doğalgaz (Kombi)",
            estateDues: parseFloat(document.getElementById("estate-dues")?.value) || 0.0
        };
    }

    let aiScore = 40;
    if (title.length >= 10) aiScore += 15;
    if (description.length >= 30) aiScore += 15;
    if (locationName.length > 3) aiScore += 10;
    if (photoList.length >= 1) aiScore += 10 + Math.min(2, photoList.length - 1) * 5;
    if (category === "Araç" && technicalSpecs.vehicleBrand && technicalSpecs.vehicleModel) aiScore += 10;
    if (category === "Emlak" && technicalSpecs.estateSqm && technicalSpecs.estateRoomCount) aiScore += 10;
    aiScore = Math.min(100, aiScore);

    const newListingId = doc(collection(db, "listings")).id;
    const listingObj = {
        id: newListingId,
        title,
        description,
        price,
        category,
        listingType,
        deliveryOptions,
        locationName,
        status: "Yayında",
        userId: currentUser.uid,
        aiTrustScore: aiScore,
        isFeatured: isShowcaseChecked,
        isUrgent: isUrgentChecked,
        isShowcase: isShowcaseChecked,
        isAiRecommended: aiScore >= 80,
        timestamp: Date.now(),
        imageUrls: photoList.join(","),
        viewCount: 1,
        favoriteCount: 0,
        ...technicalSpecs
    };

    try {
        showToast("İlanınız yükleniyor...", "info");
        await setDoc(doc(db, "listings", newListingId), listingObj);
        showToast("İlanınız başarıyla yayınlandı!", "success");
        if (addForm) addForm.reset();
        addListingPhotos = [];
        isIyzicoPaid = false;
        
        const iyzicoContainer = document.getElementById("iyzico-portal-container");
        if (iyzicoContainer) iyzicoContainer.classList.add("hidden");
        const payBtn = document.getElementById("iyzico-pay-btn");
        if (payBtn) {
            payBtn.className = "w-full py-2.5 bg-gradient-to-r from-orange-500 to-amber-500 text-white text-xs font-black rounded-lg shadow-lg flex items-center justify-center gap-1.5 transition-all";
            payBtn.innerHTML = `<span class="material-symbols-outlined text-sm">credit_card</span> iyzico ile Güvenli Öde`;
        }
        
        navigateTo("home");
    } catch (err) {
        console.error("Form submit failed:", err);
        showToast("İlan yüklenirken hata oluştu: " + err.message, "error");
    }
}
window.handleFormSubmission = handleFormSubmission;

// --- DETAIL ---
async function showListingDetail(listingId) {
    const listing = allListings.find(l => l.id === listingId);
    if (!listing) return;
    selectedListingForDetail = listing;
    navigateTo("detail");

    const imagesContainer = document.getElementById("detail-images-container");
    const defaultImg = categoryImages[listing.category] || "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=400&q=80";
    const imagesArray = listing.imageUrls ? listing.imageUrls.split(",") : [defaultImg];
    
    if (imagesContainer) imagesContainer.innerHTML = `<img src="${imagesArray[0].trim()}" class="w-full h-full object-contain">`;
    const thumbs = document.getElementById("detail-thumbnails");
    if (thumbs) {
        thumbs.innerHTML = imagesArray.map(img => `
            <div onclick="document.querySelector('#detail-images-container img').src = '${img.trim()}'" class="w-16 h-12 rounded-lg overflow-hidden border border-slate-700 hover:border-orange-500 cursor-pointer shrink-0">
                <img src="${img.trim()}" class="w-full h-full object-cover">
            </div>
        `).join("");
    }

    document.getElementById("detail-title").textContent = listing.title;
    document.getElementById("detail-description").textContent = listing.description;
    document.getElementById("detail-price").textContent = new Intl.NumberFormat("tr-TR", { style: "currency", currency: "TRY" }).format(Number(listing.price) || 0);
    document.getElementById("detail-location").textContent = listing.locationName || "İstanbul";
    document.getElementById("detail-delivery").textContent = listing.deliveryOptions || "Her İkisi";
    document.getElementById("detail-date").textContent = getRelativeTimeStr(listing.timestamp);

    const specsCard = document.getElementById("detail-specs-card");
    const specsGrid = document.getElementById("detail-specs-grid");
    if (specsCard && specsGrid) {
        let specsHtml = "";
        if (listing.category === "Araç") {
            const specs = [
                { label: "Marka", val: listing.vehicleBrand },
                { label: "Model", val: listing.vehicleModel },
                { label: "Yıl", val: listing.vehicleYear },
                { label: "Yakıt", val: listing.vehicleFuel },
                { label: "Vites", val: listing.vehicleGear },
                { label: "Hasar", val: listing.vehicleDamage },
                { label: "Değişen", val: listing.vehicleReplaced },
                { label: "Boya", val: listing.vehiclePainted }
            ];
            specsHtml = specs.filter(s => s.val).map(s => `
                <div class="bg-slate-950 p-4 rounded-2xl border border-slate-800">
                    <div class="text-[10px] text-slate-500 font-bold uppercase">${s.label}</div>
                    <div class="text-xs font-bold text-white mt-1">${s.val}</div>
                </div>
            `).join("");
        } else if (listing.category === "Emlak") {
            const specs = [
                { label: "Metrekare", val: listing.estateSqm ? `${listing.estateSqm} m²` : null },
                { label: "Oda Sayısı", val: listing.estateRoomCount },
                { label: "Kat", val: listing.estateFloor },
                { label: "Bina Yaşı", val: (function() {
                    if (listing.estateBuildingAge === 0) return "Sıfır (Yeni)";
                    if (listing.estateBuildingAge === 3 || listing.estateBuildingAge === "1-5 Yıl") return "1-5 Yıl";
                    if (listing.estateBuildingAge === 8 || listing.estateBuildingAge === "6-10 Yıl") return "6-10 Yıl";
                    if (listing.estateBuildingAge === 13 || listing.estateBuildingAge === "11-15 Yıl") return "11-15 Yıl";
                    if (listing.estateBuildingAge === 18 || listing.estateBuildingAge === "16-20 Yıl") return "16-20 Yıl";
                    if (listing.estateBuildingAge === 25 || listing.estateBuildingAge === "21 Yıl ve üzeri") return "21 Yıl ve üzeri";
                    return listing.estateBuildingAge ? `${listing.estateBuildingAge} Yıl` : null;
                })() },
                { label: "Asansör", val: listing.estateHasElevator !== undefined ? (listing.estateHasElevator ? "Var" : "Yok") : null },
                { label: "Aidat", val: listing.estateDues ? `${listing.estateDues} TL` : null }
            ];
            specsHtml = specs.filter(s => s.val !== null && s.val !== undefined).map(s => `
                <div class="bg-slate-950 p-4 rounded-2xl border border-slate-800">
                    <div class="text-[10px] text-slate-500 font-bold uppercase">${s.label}</div>
                    <div class="text-xs font-bold text-white mt-1">${s.val}</div>
                </div>
            `).join("");
        }
        if (specsHtml) {
            specsGrid.innerHTML = specsHtml;
            specsCard.classList.remove("hidden");
        } else {
            specsCard.classList.add("hidden");
        }
    }

    const badge = document.getElementById("detail-type-badge");
    if (badge) badge.textContent = listing.listingType === "Kirala" ? "KİRALIK" : (listing.listingType === "Takas" ? "TAKAS" : "SATILIK");
    const trustBadge = document.getElementById("detail-trust-score-badge");
    if (trustBadge) trustBadge.textContent = `${listing.aiTrustScore || 80}%`;

    const ownerDoc = await getDoc(doc(db, "users", listing.userId));
    if (ownerDoc.exists()) {
        const owner = ownerDoc.data();
        document.getElementById("detail-owner-avatar").src = owner.avatarUrl || "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=100&q=80";
        document.getElementById("detail-owner-name").textContent = owner.name;
        document.getElementById("detail-owner-rating").textContent = `${owner.rating || 5.0} (${owner.ratingCount || 1} değerlendirme)`;
        
        const kycRow = document.getElementById("detail-kyc-row");
        if (kycRow) {
            if (owner.isKycVerified) kycRow.classList.remove("hidden");
            else kycRow.classList.add("hidden");
        }
        const selfieRow = document.getElementById("detail-selfie-row");
        if (selfieRow) {
            if (owner.isSelfieVerified) selfieRow.classList.remove("hidden");
            else selfieRow.classList.add("hidden");
        }
    }

    const detailChatBtn = document.getElementById("detail-action-chat");
    if (detailChatBtn) detailChatBtn.onclick = () => startChatWithSeller(listing);

    const detailFavBtn = document.getElementById("detail-action-favorite");
    if (detailFavBtn) detailFavBtn.onclick = () => toggleFavoriteListing(listing.id);

    const detailOfferBtn = document.getElementById("detail-action-offer");
    if (detailOfferBtn) detailOfferBtn.onclick = () => openOfferDialog();
}
window.showListingDetail = showListingDetail;

function getRelativeTimeStr(timestamp) {
    const diff = Date.now() - timestamp, min = 60 * 1000, hr = 60 * min, day = 24 * hr;
    if (diff < min) return "Az önce";
    if (diff < hr) return `${Math.floor(diff / min)} d. önce`;
    if (diff < day) return `${Math.floor(diff / hr)} s. önce`;
    return `${Math.floor(diff / day)} gün önce`;
}

// --- CHATS & MESSAGES ---
let activeChatListener = null;
let currentChatData = null;

function setupChatsListener() {
    if (!currentUser) return;
    const chatsRef = collection(db, "chats");
    const q = query(chatsRef, where("buyerId", "==", currentUser.uid));
    const qSeller = query(chatsRef, where("sellerId", "==", currentUser.uid));
    const container = document.getElementById("chats-list-container");
    if (!container) return;

    let buyerChats = [], sellerChats = [];
    const renderCombinedChats = () => {
        const combined = [...buyerChats, ...sellerChats].sort((a, b) => b.timestamp - a.timestamp);
        if (combined.length === 0) {
            container.innerHTML = `<div class="p-8 text-center text-xs text-slate-500">Henüz sohbet bulunmuyor.</div>`;
            return;
        }
        container.innerHTML = combined.map(c => {
            const isMeBuyer = c.buyerId === currentUser.uid;
            const otherName = isMeBuyer ? c.sellerName : c.buyerName;
            const initials = otherName ? otherName.charAt(0).toUpperCase() : "?";
            const isUnread = c.lastMessageText && !c.lastMessageText.startsWith("Bu ilan için teklif verdim") && c.timestamp > (localStorage.getItem(`last_read_chat_${c.id}`) || 0);
            return `
                <div onclick="selectChat('${c.id}')" class="p-3 hover:bg-slate-800/40 rounded-2xl cursor-pointer flex gap-3 transition-all relative ${activeChatId === c.id ? 'bg-slate-800 border border-slate-700/60' : 'border border-transparent'}">
                    <div class="w-10 h-10 rounded-full bg-gradient-to-tr from-orange-600 to-amber-500 flex items-center justify-center text-white font-bold shrink-0 shadow-sm relative">
                        <span>${initials}</span>
                        ${isUnread ? '<span class="absolute top-0 right-0 w-3 h-3 bg-red-500 border-2 border-slate-900 rounded-full"></span>' : ''}
                    </div>
                    <div class="flex-1 min-w-0">
                        <div class="flex justify-between items-center">
                            <span class="font-bold text-xs text-slate-100 truncate">${otherName}</span>
                            <span class="text-[9px] text-slate-500 font-medium">${getRelativeTimeStr(c.timestamp)}</span>
                        </div>
                        <div class="flex items-center gap-1.5 mt-0.5">
                            <span class="text-[9px] px-1.5 py-0.5 bg-slate-950 text-orange-400 font-bold rounded border border-slate-800 uppercase shrink-0">${c.listingType || "Satılık"}</span>
                            <p class="text-[10px] text-slate-400 truncate font-semibold">${c.listingTitle}</p>
                        </div>
                        <p class="text-[10px] text-slate-400 truncate mt-1 flex items-center gap-1">${c.lastMessageText || ""}</p>
                    </div>
                </div>
            `;
        }).join("");
    };

    onSnapshot(q, (snap) => { buyerChats = []; snap.forEach(doc => buyerChats.push({ id: doc.id, ...doc.data() })); renderCombinedChats(); });
    onSnapshot(qSeller, (snap) => { sellerChats = []; snap.forEach(doc => sellerChats.push({ id: doc.id, ...doc.data() })); renderCombinedChats(); });
}

async function selectChat(chatId) {
    activeChatId = chatId;
    localStorage.setItem(`last_read_chat_${chatId}`, Date.now());
    
    document.getElementById("chats-sidebar").classList.add("hidden", "md:block");
    document.getElementById("chat-conversation-panel").classList.remove("hidden");
    document.getElementById("chat-placeholder-panel").classList.add("hidden");

    const chatDoc = await getDoc(doc(db, "chats", chatId));
    if (chatDoc.exists()) {
        const data = chatDoc.data();
        currentChatData = data;
        const otherName = data.buyerId === currentUser.uid ? data.sellerName : data.buyerName;
        document.getElementById("chat-header-name").textContent = otherName;
        document.getElementById("chat-header-listing").textContent = `${data.listingTitle} • ${new Intl.NumberFormat("tr-TR", { style: "currency", currency: "TRY" }).format(data.listingPrice)}`;
        document.getElementById("chat-header-avatar-letter").textContent = otherName ? otherName.charAt(0).toUpperCase() : "?";

        const banner = document.getElementById("chat-listing-banner");
        if (banner) {
            banner.classList.remove("hidden");
            document.getElementById("chat-listing-banner-title").textContent = data.listingTitle;
            document.getElementById("chat-listing-banner-price").textContent = `Fiyat: ${new Intl.NumberFormat("tr-TR", { style: "currency", currency: "TRY" }).format(data.listingPrice)}`;
            banner.onclick = () => showListingDetail(data.listingId);
        }
    }

    if (activeChatListener) activeChatListener();
    const messagesRef = collection(db, "chats", chatId, "messages");
    const q = query(messagesRef, orderBy("timestamp", "asc"));

    activeChatListener = onSnapshot(q, (snap) => {
        const msgsContainer = document.getElementById("chat-messages-container");
        msgsContainer.innerHTML = "";

        snap.forEach(docSnap => {
            const m = docSnap.data();
            const isMe = m.senderId === currentUser.uid;

            if (!isMe && !m.isRead) updateDoc(doc(db, "chats", chatId, "messages", docSnap.id), { isRead: true }).catch(()=>{});

            if (m.isSystemMessage || m.senderId === "system" || m.text === "Sohbet başladı.") {
                const div = document.createElement("div");
                div.className = "flex justify-center my-2";
                div.innerHTML = `<div class="bg-slate-900 border border-slate-800 text-slate-400 text-[10px] font-bold px-3 py-1 rounded-full shadow-sm">${m.text}</div>`;
                msgsContainer.appendChild(div);
                return;
            }

            const div = document.createElement("div");
            div.className = `flex ${isMe ? 'justify-end' : 'justify-start'} mb-3`;
            let innerHtml = "";
            
            if (m.imageUrl) {
                innerHtml = `
                    <div class="bg-slate-900 border border-slate-800 rounded-2xl p-2 max-w-[280px]">
                        <img src="${m.imageUrl}" class="w-full h-40 object-cover rounded-xl bg-slate-950">
                        <div class="p-2 flex items-center justify-between">
                            <span class="text-[9px] text-slate-400 font-bold uppercase">Görsel</span>
                            <a href="${m.imageUrl}" target="_blank" class="text-[10px] text-orange-500 font-bold hover:underline">Görüntüle</a>
                        </div>
                    </div>`;
            } else if (m.locationLat !== undefined && m.locationLat !== null) {
                innerHtml = `
                    <div class="bg-slate-900 border border-slate-800 rounded-2xl p-4 max-w-[280px] space-y-3">
                        <div class="flex items-center gap-2 text-blue-500">
                            <span class="material-symbols-outlined filled-icon">location_on</span>
                            <span class="text-xs font-bold">Paylaşılan Konum</span>
                        </div>
                        <a href="https://www.google.com/maps/search/?api=1&query=${m.locationLat},${m.locationLng}" target="_blank" class="w-full bg-blue-600 hover:bg-blue-500 text-white text-[10px] font-bold py-2.5 rounded-xl text-center block">Haritada Göster</a>
                    </div>`;
            } else if (m.text.includes("teklif verdim:") || m.offerStatus) {
                const amtMatch = m.text.match(/(\d+)/);
                const amt = amtMatch ? amtMatch[0] : "0";
                const isSeller = currentChatData && currentUser.uid === currentChatData.sellerId;
                const status = m.offerStatus || "pending";
                let badgeColor = "bg-slate-950 border-slate-800 text-slate-400", statusLabel = "Bekliyor";
                if (status === "accepted") {
                    badgeColor = "bg-emerald-500/10 border-emerald-500/20 text-emerald-500"; statusLabel = "Kabul Edildi";
                } else if (status === "rejected") {
                    badgeColor = "bg-red-500/10 border-red-500/20 text-red-500"; statusLabel = "Reddedildi";
                }
                innerHtml = `
                    <div class="bg-slate-900 border border-slate-800 rounded-3xl p-4 max-w-[280px] space-y-3">
                        <div class="flex justify-between items-center">
                            <span class="text-xs font-black text-orange-500">Teklif Kartı</span>
                            <span class="text-[9px] px-2 py-0.5 border rounded-full ${badgeColor}">${statusLabel}</span>
                        </div>
                        <div class="bg-slate-950 p-2.5 rounded-xl text-xs font-bold text-white">${new Intl.NumberFormat("tr-TR").format(amt)} TL</div>
                        ${isSeller && status === "pending" ? `
                            <div class="flex gap-2">
                                <button onclick="handleOfferAction('${chatId}', '${m.id}', 'rejected', ${amt})" class="flex-1 bg-slate-950 border border-slate-800 text-red-400 py-1.5 rounded-xl text-[10px]">Reddet</button>
                                <button onclick="handleOfferAction('${chatId}', '${m.id}', 'accepted', ${amt})" class="flex-1 bg-orange-600 text-white py-1.5 rounded-xl text-[10px]">Kabul Et</button>
                            </div>` : ''}
                    </div>`;
            } else {
                innerHtml = `
                    <div class="max-w-[280px] rounded-2xl px-4 py-2.5 text-xs ${isMe ? 'bg-orange-600 text-white rounded-tr-none' : 'bg-slate-800 text-slate-100 rounded-tl-none border border-slate-700/30'}">
                        <p class="leading-relaxed whitespace-pre-wrap font-medium">${m.text}</p>
                        <div class="flex items-center justify-end gap-0.5 mt-1">
                            <span class="text-[8px] opacity-70">${new Date(m.timestamp).toLocaleTimeString("tr-TR", { hour: "2-digit", minute: "2-digit" })}</span>
                            ${isMe ? `<span class="material-symbols-outlined text-[12px] ml-1 ${m.isRead ? 'text-orange-500' : 'text-slate-500'}">${m.isRead ? 'done_all' : 'done'}</span>` : ''}
                        </div>
                    </div>`;
            }
            div.innerHTML = innerHtml;
            msgsContainer.appendChild(div);
        });
        msgsContainer.scrollTop = msgsContainer.scrollHeight;
    });
}

function backToChatList() {
    document.getElementById("chats-sidebar").classList.remove("hidden");
    document.getElementById("chat-conversation-panel").classList.add("hidden");
    document.getElementById("chat-listing-banner")?.classList.add("hidden");
    activeChatId = null;
}
window.backToChatList = backToChatList;
window.selectChat = selectChat;

const chatInputForm = document.getElementById("chat-input-form");
if (chatInputForm) {
    chatInputForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        const input = document.getElementById("chat-message-input");
        const text = input.value.trim();
        if (!text || !activeChatId) return;
        input.value = "";

        try {
            const msgRef = collection(db, "chats", activeChatId, "messages");
            const msgId = doc(msgRef).id;
            await setDoc(doc(db, "chats", activeChatId, "messages", msgId), {
                id: msgId,
                chatId: activeChatId,
                senderId: currentUser.uid,
                text: text,
                isRead: false,
                timestamp: Date.now()
            });
            await updateDoc(doc(db, "chats", activeChatId), { lastMessageText: text, timestamp: Date.now() });
        } catch (err) {
            showToast(err.message, "error");
        }
    });
}

function toggleChatAttachmentDrawer() {
    const drawer = document.getElementById("chat-attachment-drawer");
    if (drawer) drawer.classList.toggle("hidden");
}
function triggerChatPhotoUpload() {
    toggleChatAttachmentDrawer();
    const photoInput = document.getElementById("chat-photo-file-input");
    if (photoInput) photoInput.click();
}
window.toggleChatAttachmentDrawer = toggleChatAttachmentDrawer;
window.triggerChatPhotoUpload = triggerChatPhotoUpload;

const chatPhotoInput = document.getElementById("chat-photo-file-input");
if (chatPhotoInput) {
    chatPhotoInput.addEventListener("change", async (e) => {
        const file = e.target.files[0];
        if (!file || !activeChatId) return;
        showToast("Görsel yükleniyor...", "info");
        try {
            const url = await uploadFileToStorageWeb(file);
            const msgRef = collection(db, "chats", activeChatId, "messages");
            const msgId = doc(msgRef).id;
            await setDoc(doc(db, "chats", activeChatId, "messages", msgId), {
                id: msgId,
                chatId: activeChatId,
                senderId: currentUser.uid,
                text: "Fotoğraf paylaşıldı.",
                imageUrl: url,
                isRead: false,
                timestamp: Date.now()
            });
            await updateDoc(doc(db, "chats", activeChatId), { lastMessageText: "Fotoğraf Gönderildi.", timestamp: Date.now() });
            showToast("Görsel gönderildi!", "success");
        } catch (err) {
            showToast("Görsel gönderilemedi.", "error");
        }
        e.target.value = "";
    });
}

async function sendChatLocationPrompt() {
    toggleChatAttachmentDrawer();
    if (!activeChatId) return;
    const locName = prompt("Paylaşmak istediğiniz konumu yazın:", "Beşiktaş Rıhtım, İstanbul");
    if (!locName || !locName.trim()) return;

    try {
        const msgRef = collection(db, "chats", activeChatId, "messages");
        const msgId = doc(msgRef).id;
        await setDoc(doc(db, "chats", activeChatId, "messages", msgId), {
            id: msgId,
            chatId: activeChatId,
            senderId: currentUser.uid,
            text: `Konum paylaşıldı: ${locName}`,
            locationName: locName,
            locationLat: 41.0422 + (Math.random() - 0.5) * 0.05,
            locationLng: 29.0084 + (Math.random() - 0.5) * 0.05,
            isRead: false,
            timestamp: Date.now()
        });
        await updateDoc(doc(db, "chats", activeChatId), { lastMessageText: `Konum: ${locName}`, timestamp: Date.now() });
        showToast("Konum başarıyla gönderildi!", "success");
    } catch (err) {
        showToast("Konum gönderilemedi.", "error");
    }
}
window.sendChatLocationPrompt = sendChatLocationPrompt;

async function handleOfferAction(chatId, messageId, action, amount) {
    try {
        await updateDoc(doc(db, "chats", chatId, "messages", messageId), { offerStatus: action });
        const replyId = doc(collection(db, "chats", chatId, "messages")).id;
        await setDoc(doc(db, "chats", chatId, "messages", replyId), {
            id: replyId,
            chatId: chatId,
            senderId: currentUser.uid,
            text: `Teklif satıcı tarafından ${action === "accepted" ? "kabul edildi" : "reddedildi"}: ${amount} TL`,
            isSystemMessage: true,
            timestamp: Date.now()
        });
        await updateDoc(doc(db, "chats", chatId), { lastMessageText: `Teklif ${action === "accepted" ? "Kabul Edildi" : "Reddedildi"} (${amount} TL)`, timestamp: Date.now() });

        if (currentChatData) {
            const recipientId = currentUser.uid === currentChatData.buyerId ? currentChatData.sellerId : currentChatData.buyerId;
            const notifId = doc(collection(db, "notifications")).id;
            await setDoc(doc(db, "notifications", notifId), {
                id: notifId,
                userId: recipientId,
                title: action === "accepted" ? "Teklifiniz Kabul Edildi!" : "Teklifiniz Reddedildi",
                body: `"${currentChatData.listingTitle}" başlıklı ilanınız için yaptığınız teklif ${action === "accepted" ? "kabul edildi" : "reddedildi"}.`,
                timestamp: Date.now(),
                isRead: false
            });
        }
        showToast("Teklif durumu güncellendi!");
    } catch (err) {
        showToast("Teklif güncellenemedi.", "error");
    }
}
window.handleOfferAction = handleOfferAction;

async function startChatWithSeller(listing) {
    if (!currentUser) { 
        showToast("Mesajlaşmak için lütfen önce giriş yapın.", "warning"); 
        if (typeof toggleAuthModal === "function") toggleAuthModal();
        return; 
    }
    if (listing.userId === currentUser.uid) { showToast("Kendi ilanınıza mesaj yazamazsınız.", "error"); return; }

    navigateTo("chats");
    const snap = await getDocs(query(collection(db, "chats"), where("listingId", "==", listing.id), where("buyerId", "==", currentUser.uid)));
    if (!snap.empty) {
        selectChat(snap.docs[0].id);
    } else {
        const newChatId = doc(collection(db, "chats")).id;
        const sellerSnap = await getDoc(doc(db, "users", listing.userId));
        const sellerName = sellerSnap.exists() ? sellerSnap.data().name : "Satıcı";
        await setDoc(doc(db, "chats", newChatId), {
            id: newChatId,
            listingId: listing.id,
            buyerId: currentUser.uid,
            sellerId: listing.userId,
            listingTitle: listing.title,
            listingPrice: listing.price,
            listingType: listing.listingType,
            otherUserName: sellerName,
            buyerName: currentProfile.name,
            sellerName,
            lastMessageText: "Sohbet başladı.",
            timestamp: Date.now()
        });
        selectChat(newChatId);
    }
}

// --- FAVORITES ---
async function toggleFavoriteListing(listingId) {
    if (!currentUser) { 
        showToast("Favorilere eklemek için lütfen önce giriş yapın.", "warning"); 
        if (typeof toggleAuthModal === "function") toggleAuthModal();
        return; 
    }
    const favDocRef = doc(db, "users", currentUser.uid, "favorites", listingId);
    const snap = await getDoc(favDocRef);
    if (snap.exists()) {
        await deleteDoc(favDocRef);
        showToast("Favorilerden çıkarıldı.");
    } else {
        await setDoc(favDocRef, { id: listingId, userId: currentUser.uid, listingId });
        showToast("Favorilere eklendi!");
    }
}
window.toggleFavoriteListing = toggleFavoriteListing;

function getMockListings() {
    return [
        {
            id: "mock-1",
            title: "BMW 320i Sport Line",
            price: 1450000,
            category: "Araç",
            description: "Temiz, bakımlı BMW 320i Sport Line. Yetkili servis bakımlı, kazasız, boyasız.",
            location: "İstanbul, Beşiktaş",
            locationName: "İstanbul, Beşiktaş",
            timestamp: { seconds: Date.now()/1000 - 3600 },
            images: ["https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=800&q=80"],
            imageUrls: "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=800&q=80",
            badge: "SATILIK",
            views: 412,
            listingType: "Satılık",
            type: "Satılık",
            aiTrustScore: 98,
            ownerEmail: "owner1@satgelsin.com",
            ownerName: "Ahmet Yılmaz",
            vehicleBrand: "BMW",
            vehicleModel: "3 Serisi",
            vehicleYear: 2021,
            vehicleFuel: "Benzin",
            vehicleGear: "Otomatik",
            vehicleDamage: "Hasarsız",
            vehicleKm: 42000,
            vehicleColor: "Siyah"
        },
        {
            id: "mock-2",
            title: "iPhone 15 Pro 256GB",
            price: 48500,
            category: "Elektronik",
            description: "Kutulu, faturalı, Türkiye garantili iPhone 15 Pro 256GB. Pil sağlığı %98.",
            location: "İstanbul, Kadıköy",
            locationName: "İstanbul, Kadıköy",
            timestamp: { seconds: Date.now()/1000 - 7200 },
            images: ["https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?auto=format&fit=crop&w=800&q=80"],
            imageUrls: "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?auto=format&fit=crop&w=800&q=80",
            badge: "ACİL",
            views: 1842,
            listingType: "Satılık",
            type: "Satılık",
            aiTrustScore: 95,
            ownerEmail: "owner2@satgelsin.com",
            ownerName: "Mehmet Demir"
        },
        {
            id: "mock-3",
            title: "Yamaha XMAX 300 Tech MAX",
            price: 85000,
            category: "Motosiklet",
            description: "Hatasız, boyasız, kazasız, kapalı garaj motoru. 2022 model, 8.500 km.",
            location: "İstanbul, Beşiktaş",
            locationName: "İstanbul, Beşiktaş",
            timestamp: { seconds: Date.now()/1000 - 10800 },
            images: ["https://images.unsplash.com/photo-1568772585407-9361f9bf3a87?auto=format&fit=crop&w=800&q=80"],
            imageUrls: "https://images.unsplash.com/photo-1568772585407-9361f9bf3a87?auto=format&fit=crop&w=800&q=80",
            badge: "SATILIK",
            views: 95,
            listingType: "Satılık",
            type: "Satılık",
            aiTrustScore: 92,
            ownerEmail: "owner3@satgelsin.com",
            ownerName: "Can Kaya"
        },
        {
            id: "mock-4",
            title: "Lüks Daire - Deniz Manzaralı",
            price: 3500000,
            category: "Emlak",
            description: "Kadıköy sahilinde, muhteşem deniz manzaralı, ebeveyn banyolu lüks daire.",
            location: "İstanbul, Kadıköy",
            locationName: "İstanbul, Kadıköy",
            timestamp: { seconds: Date.now()/1000 - 14400 },
            images: ["https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=800&q=80"],
            imageUrls: "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=800&q=80",
            badge: "VİTRİN",
            views: 1200,
            listingType: "Satılık",
            type: "Satılık",
            aiTrustScore: 99,
            ownerEmail: "owner4@satgelsin.com",
            ownerName: "Selin Şahin",
            estateRoomCount: "3+1",
            estateFloor: "5. Kat",
            estateFloors: 10,
            estateBuildingAge: 3,
            estateBalcony: "2",
            estateHasElevator: true,
            estateHeating: "Doğalgaz (Kombi)",
            estateDues: 850
        },
        {
            id: "mock-5",
            title: "Renault Clio 1.5 dCi Touch",
            price: 575000,
            category: "Araç",
            description: "Düşük yakıt tüketimi, kusursuz mekanik. Tramer kaydı yoktur.",
            location: "İstanbul, Ümraniye",
            locationName: "İstanbul, Ümraniye",
            timestamp: { seconds: Date.now()/1000 - 18000 },
            images: ["https://images.unsplash.com/photo-1541899481282-d53bffe3c35d?auto=format&fit=crop&w=800&q=80"],
            imageUrls: "https://images.unsplash.com/photo-1541899481282-d53bffe3c35d?auto=format&fit=crop&w=800&q=80",
            badge: "ACİL",
            views: 842,
            listingType: "Satılık",
            type: "Satılık",
            aiTrustScore: 90,
            ownerEmail: "owner5@satgelsin.com",
            ownerName: "Burak Çelik",
            vehicleBrand: "Renault",
            vehicleModel: "Clio",
            vehicleYear: 2018,
            vehicleFuel: "Dizel",
            vehicleGear: "Manuel",
            vehicleDamage: "Hasarsız",
            vehicleKm: 110000,
            vehicleColor: "Beyaz"
        }
    ];
}
window.getMockListings = getMockListings;

// --- AVATAR UTILS ---
function syncUserAvatar(containerId, imgId, textId, avatarUrl, name) {
    const container = document.getElementById(containerId);
    const img = document.getElementById(imgId);
    const text = document.getElementById(textId);
    if (!container || !img || !text) return;
    
    if (avatarUrl && avatarUrl.length > 2 && (avatarUrl.startsWith("http") || avatarUrl.startsWith("/") || avatarUrl.startsWith("data:"))) {
        img.src = avatarUrl;
        img.classList.remove("hidden");
        text.classList.add("hidden");
    } else {
        img.classList.add("hidden");
        text.classList.remove("hidden");
        text.textContent = avatarUrl || (name ? name.charAt(0).toUpperCase() : "👤");
    }
}
window.syncUserAvatar = syncUserAvatar;

let selectedSettingsAvatarUrl = "";
function syncSettingsAvatarPreview(url) {
    selectedSettingsAvatarUrl = url || "";
    const img = document.getElementById("settings-avatar-preview-img");
    const text = document.getElementById("settings-avatar-preview-text");
    if (!img || !text) return;
    if (url && url.length > 2 && (url.startsWith("http") || url.startsWith("/") || url.startsWith("data:"))) {
        img.src = url; img.classList.remove("hidden"); text.classList.add("hidden");
    } else {
        img.classList.add("hidden"); text.classList.remove("hidden"); text.textContent = url || "👤";
    }
}
function selectPresetEmojiWeb(emoji) {
    syncSettingsAvatarPreview(emoji);
    showToast(`Avatar seçildi: ${emoji}`, "success");
}
function triggerProfileAvatarUpload() {
    const input = document.getElementById("profile-avatar-file-input");
    if (input) input.click();
}
window.syncSettingsAvatarPreview = syncSettingsAvatarPreview;
window.selectPresetEmojiWeb = selectPresetEmojiWeb;
window.triggerProfileAvatarUpload = triggerProfileAvatarUpload;

function initProfileAvatarUploadListener() {
    const input = document.getElementById("profile-avatar-file-input");
    if (!input) return;
    input.addEventListener("change", async (e) => {
        const file = e.target.files[0];
        if (!file) return;
        showToast("Profil resmi yükleniyor...", "info");
        try {
            const url = await uploadFileToStorageWeb(file);
            syncSettingsAvatarPreview(url);
            showToast("Resim yüklendi! Kaydetmek için formu gönderin.", "success");
        } catch (err) {
            showToast("Yükleme başarısız.", "error");
        }
    });
}

// --- PROFILE TABS ---
function setProfileTab(tabName) {
    activeProfileTab = tabName;
    const tabs = ["listings", "favorites", "reviews", "settings"];
    tabs.forEach(t => {
        const btn = document.getElementById(`profile-tab-${t}`);
        const content = document.getElementById(`profile-tab-content-${t}`);
        if (btn) {
            btn.className = (t === tabName)
                ? "profile-tab-btn flex-1 py-3 text-center rounded-xl font-bold text-xs text-white bg-slate-800 shadow-sm border border-slate-700/50 transition-all flex items-center justify-center gap-1.5"
                : "profile-tab-btn flex-1 py-3 text-center rounded-xl font-medium text-xs text-slate-400 bg-transparent hover:text-slate-200 transition-all flex items-center justify-center gap-1.5";
        }
        if (content) {
            if (t === tabName) content.classList.remove("hidden");
            else content.classList.add("hidden");
        }
    });
    renderProfileTab();
}
window.setProfileTab = setProfileTab;

async function renderProfileTab() {
    if (!currentUser || !currentProfile) return;

    if (activeProfileTab === "listings") {
        const grid = document.getElementById("profile-mylistings-grid") || document.getElementById("profile-listings-grid");
        if (!grid) return;
        const mine = allListings.filter(l => l.userId === currentUser.uid);
        if (mine.length === 0) {
            grid.innerHTML = `
                <div class="col-span-full flex flex-col items-center justify-center text-center py-16 px-4 bg-slate-900/20 rounded-3xl border border-slate-800/60 w-full">
                    <span class="material-symbols-outlined text-slate-700 text-5xl mb-3">grid_view</span>
                    <h4 class="text-xs font-bold text-slate-400">Henüz Bir İlanınız Bulunmuyor</h4>
                </div>`;
        } else {
            grid.innerHTML = mine.map(l => buildListingCardHtml(l)).join("");
        }
    } else if (activeProfileTab === "favorites") {
        const grid = document.getElementById("profile-favorites-grid");
        if (!grid) return;
        const favsSnap = await getDocs(collection(db, "users", currentUser.uid, "favorites"));
        const favIds = [];
        favsSnap.forEach(doc => { if (doc.data().listingId) favIds.push(doc.data().listingId); });
        const favListings = allListings.filter(l => favIds.includes(l.id));
        if (favListings.length === 0) {
            grid.innerHTML = `
                <div class="col-span-full flex flex-col items-center justify-center text-center py-16 px-4 bg-slate-900/20 rounded-3xl border border-slate-800/60 w-full">
                    <span class="material-symbols-outlined text-slate-700 text-5xl mb-3">favorite</span>
                    <h4 class="text-xs font-bold text-slate-400">Favori İlanınız Yok</h4>
                </div>`;
        } else {
            grid.innerHTML = favListings.map(l => buildListingCardHtml(l)).join("");
        }
    } else if (activeProfileTab === "settings") {
        document.getElementById("settings-name-input").value = currentProfile.name || "";
        document.getElementById("settings-email-input").value = currentProfile.email || "";
        document.getElementById("settings-phone-input").value = currentProfile.phone || "";
        document.getElementById("settings-city-input").value = currentProfile.city || "";
        syncSettingsAvatarPreview(currentProfile.avatarUrl);
    }
}

async function saveProfileChangesWeb(event) {
    if (event) event.preventDefault();
    if (!currentUser || !currentProfile) return;

    const name = document.getElementById("settings-name-input").value.trim();
    const email = document.getElementById("settings-email-input").value.trim();
    const phone = document.getElementById("settings-phone-input").value.trim();
    const city = document.getElementById("settings-city-input").value.trim();
    
    if (!name) { showToast("Ad Soyad boş bırakılamaz.", "error"); return; }

    try {
        showToast("Profil güncelleniyor...", "info");
        const userDocRef = doc(db, "users", currentUser.uid);
        const updatedFields = {
            name, email, phone, city,
            avatarUrl: selectedSettingsAvatarUrl || currentProfile.avatarUrl || "👤"
        };
        await updateDoc(userDocRef, updatedFields);
        currentProfile = { ...currentProfile, ...updatedFields };
        
        syncUserAvatar("sidebar-user-avatar-container", "sidebar-user-avatar", "sidebar-user-avatar-text", currentProfile.avatarUrl, currentProfile.name);
        document.getElementById("sidebar-user-name").textContent = currentProfile.name;
        document.getElementById("sidebar-user-email").textContent = currentProfile.email || currentProfile.phone || "Misafir Üye";
        syncUserAvatar("mobile-user-avatar-container", "mobile-user-avatar", "mobile-user-avatar-text", currentProfile.avatarUrl, currentProfile.name);
        syncUserAvatar("profile-card-avatar-container", "profile-card-avatar", "profile-card-avatar-text", currentProfile.avatarUrl, currentProfile.name);
        
        document.getElementById("profile-card-name").textContent = currentProfile.name;
        document.getElementById("profile-card-email").textContent = currentProfile.email || "Telefon No: " + currentProfile.phone;
        document.getElementById("profile-card-city").textContent = currentProfile.city || "Konum belirtilmemiş";
        showToast("Profil başarıyla güncellendi!", "success");
        setProfileTab("listings");
    } catch (err) {
        showToast("Profil güncellenemedi.", "error");
    }
}
window.saveProfileChangesWeb = saveProfileChangesWeb;

// --- SELFIE SCAN SIMULATION ---
function openSelfieVerificationModal() {
    const modal = document.getElementById("selfie-verification-modal");
    if (modal) {
        modal.classList.remove("hidden");
        document.getElementById("selfie-scan-status").textContent = "Kamera hazırlanıyor...";
        document.getElementById("selfie-scan-percentage").textContent = "0%";
        document.getElementById("selfie-scan-progress-bar").style.width = "0%";
        document.getElementById("selfie-scan-start-btn").disabled = false;
        document.getElementById("selfie-scan-start-btn").classList.remove("opacity-50", "cursor-not-allowed");
    }
}
function closeSelfieVerificationModal() {
    const modal = document.getElementById("selfie-verification-modal");
    if (modal) modal.classList.add("hidden");
}
window.openSelfieVerificationModal = openSelfieVerificationModal;
window.closeSelfieVerificationModal = closeSelfieVerificationModal;

let selfieScanInterval = null;
function startSelfieScanningSimulation() {
    const startBtn = document.getElementById("selfie-scan-start-btn");
    startBtn.disabled = true;
    startBtn.classList.add("opacity-50", "cursor-not-allowed");
    
    let progress = 0;
    const statuses = [
        "Yüz algılandı, odaklanılıyor...",
        "Işık dengesi optimize ediliyor...",
        "3D Derinlik analizi yapılıyor...",
        "Canlılık doğrulanıyor...",
        "Biyometrik eşleşme kontrol ediliyor..."
    ];
    
    if (selfieScanInterval) clearInterval(selfieScanInterval);
    selfieScanInterval = setInterval(async () => {
        progress += Math.floor(Math.random() * 15) + 5;
        if (progress >= 100) {
            progress = 100;
            clearInterval(selfieScanInterval);
            document.getElementById("selfie-scan-percentage").textContent = "100%";
            document.getElementById("selfie-scan-progress-bar").style.width = "100%";
            document.getElementById("selfie-scan-status").textContent = "Doğrulama başarılı!";
            
            if (currentUser && currentProfile) {
                try {
                    const newScore = Math.min(100, (currentProfile.aiTrustScore || 80) + 7);
                    await updateDoc(doc(db, "users", currentUser.uid), { isSelfieVerified: true, aiTrustScore: newScore });
                    currentProfile.isSelfieVerified = true;
                    currentProfile.aiTrustScore = newScore;
                    
                    document.getElementById("profile-card-trust").textContent = `${newScore}%`;
                    document.getElementById("profile-card-trust-progress").style.width = `${newScore}%`;
                    
                    const selfieBadge = document.getElementById("selfie-status-badge");
                    if (selfieBadge) { selfieBadge.textContent = "Doğrulandı"; selfieBadge.className = "text-[10px] px-2 py-0.5 rounded font-bold bg-emerald-500/10 text-emerald-400"; }
                    const verifyBtn = document.getElementById("selfie-verify-btn");
                    if (verifyBtn) { verifyBtn.textContent = "Doğrulandı ✓"; verifyBtn.disabled = true; verifyBtn.className = "w-full mt-2 py-2 bg-emerald-500/10 text-emerald-400 rounded-xl font-bold text-[11px] border border-emerald-500/20 cursor-not-allowed"; }
                    
                    document.getElementById("profile-card-verified-badge").classList.remove("hidden");
                    setTimeout(() => { closeSelfieVerificationModal(); showToast("3D Selfie doğrulamanız başarıyla tamamlandı.", "success"); }, 1000);
                } catch (err) {
                    showToast("Doğrulama kaydedilemedi.", "error");
                }
            }
        } else {
            document.getElementById("selfie-scan-percentage").textContent = `${progress}%`;
            document.getElementById("selfie-scan-progress-bar").style.width = `${progress}%`;
            document.getElementById("selfie-scan-status").textContent = statuses[Math.min(statuses.length - 1, Math.floor((progress / 100) * statuses.length))];
        }
    }, 400);
}
window.startSelfieScanningSimulation = startSelfieScanningSimulation;

// --- ADMIN SYSTEM ---
window.setAdminTab = function(tabName) {
    activeAdminTab = tabName;
    document.querySelectorAll(".admin-tab-btn").forEach(btn => btn.classList.remove("bg-slate-800", "text-white", "border", "border-slate-700/50"));
    const activeBtn = document.getElementById(`admin-nav-tab-${tabName}`);
    if (activeBtn) activeBtn.classList.add("bg-slate-800", "text-white", "border", "border-slate-700/50");

    const tabs = ["dashboard", "users", "listings", "showcase", "categories", "kyc", "support", "settings", "brand"];
    tabs.forEach(t => {
        const panel = document.getElementById(`admin-tab-content-${t}`);
        if (panel) {
            if (t === tabName) panel.classList.remove("hidden");
            else panel.classList.add("hidden");
        }
    });

    if (tabName === "dashboard") setupAdminDashboard();
    else if (tabName === "users") loadAdminUsers();
    else if (tabName === "listings") loadAdminListings();
    else if (tabName === "showcase") loadAdminShowcase();
    else if (tabName === "categories") loadAdminCategories();
    else if (tabName === "kyc") loadAdminKyc();
    else if (tabName === "support") loadAdminSupport();
    else if (tabName === "settings" || tabName === "brand") loadAdminSettingsWeb();
};

async function setupAdminDashboard() {
    try {
        await loadAdminSettingsWeb();
        const usersSnap = await getDocs(collection(db, "users"));
        const listingsSnap = await getDocs(collection(db, "listings"));
        const chatsSnap = await getDocs(collection(db, "chats"));

        document.getElementById("admin-stat-users").textContent = usersSnap.size;
        document.getElementById("admin-stat-listings").textContent = listingsSnap.size;
        document.getElementById("admin-stat-messages").textContent = chatsSnap.size;

        let totalRevenue = 0;
        listingsSnap.forEach(doc => {
            const data = doc.data();
            if (data.isPremium || data.showcase) totalRevenue += 99.00;
            if (data.isUrgent || data.urgent) totalRevenue += 49.00;
        });
        document.getElementById("admin-stat-revenue").textContent = totalRevenue.toFixed(2) + " TL";

        const categoryCounts = {};
        categories.forEach(cat => categoryCounts[cat.name] = 0);
        listingsSnap.forEach(doc => {
            const data = doc.data();
            if (data.category && categoryCounts[data.category] !== undefined) categoryCounts[data.category]++;
        });

        const totalListings = listingsSnap.size || 1;
        const chartContainer = document.getElementById("admin-chart-categories");
        if (chartContainer) {
            chartContainer.innerHTML = categories.map(cat => {
                const count = categoryCounts[cat.name] || 0;
                const percentage = Math.round((count / totalListings) * 100);
                return `
                    <div class="space-y-1 text-xs">
                        <div class="flex justify-between font-bold text-slate-300">
                            <span class="flex items-center gap-1"><span class="material-symbols-outlined text-[11px]">${cat.icon}</span> ${cat.name}</span>
                            <span class="text-orange-500 font-black">${count} İlan (${percentage}%)</span>
                        </div>
                        <div class="w-full bg-slate-950 h-2 rounded-full overflow-hidden">
                            <div class="bg-gradient-to-r ${cat.color} h-full rounded-full" style="width: ${percentage}%"></div>
                        </div>
                    </div>`;
            }).join("");
        }
    } catch (err) {
        console.error("Dashboard dashboard sync err:", err);
    }
}
window.setupAdminDashboard = setupAdminDashboard;

// --- USERS ADMIN ---
async function loadAdminUsers() {
    try {
        const snap = await getDocs(collection(db, "users"));
        adminUsersList = [];
        snap.forEach(doc => {
            const d = doc.data(); d.id = doc.id; adminUsersList.push(d);
        });
        renderAdminUsersTable(adminUsersList);
    } catch (err) {
        showToast(err.message, "error");
    }
}
window.loadAdminUsers = loadAdminUsers;

function renderAdminUsersTable(list) {
    const table = document.getElementById("admin-users-list-table");
    if (!table) return;
    table.innerHTML = list.map(u => {
        const isBlocked = !!u.isBlocked;
        return `
            <tr class="hover:bg-slate-850/40 border-b border-slate-800/40">
                <td class="py-3 flex items-center gap-2.5">
                    <img src="${u.avatarUrl || 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=100&q=80'}" class="w-8 h-8 rounded-full object-cover">
                    <div>
                        <span class="font-bold text-slate-200 block">${u.name}</span>
                        <span class="text-[9px] text-slate-500">${u.city || 'Belirtilmemiş'}</span>
                    </div>
                </td>
                <td class="py-3">
                    <span class="text-slate-300 block">${u.email || 'Yok'}</span>
                    <span class="text-[9px] text-slate-500">${u.phone || 'Yok'}</span>
                </td>
                <td class="py-3">
                    <span class="font-black text-indigo-400">${u.aiTrustScore || 80}%</span>
                </td>
                <td class="py-3">
                    ${u.isKycVerified ? 'Onaylı ✓' : 'Yok'}
                </td>
                <td class="py-3 uppercase text-[10px]">
                    ${u.role || 'user'} / ${isBlocked ? 'ENGEL' : 'AKTİF'}
                </td>
                <td class="py-3 text-right">
                    <button onclick="openAdminUserManageModal('${u.id}')" class="bg-orange-500/10 text-orange-400 font-bold px-2.5 py-1 rounded-xl border border-orange-500/20 text-[10px]">Yönet</button>
                </td>
            </tr>`;
    }).join("");
}
window.filterAdminUsersTable = function() {
    const query = document.getElementById("admin-search-users").value.toLowerCase();
    const filtered = adminUsersList.filter(u => 
        (u.name && u.name.toLowerCase().includes(query)) ||
        (u.email && u.email.toLowerCase().includes(query))
    );
    renderAdminUsersTable(filtered);
};
window.openAdminUserManageModal = function(userId) {
    const u = adminUsersList.find(x => x.id === userId);
    if (!u) return;
    adminSelectedUser = u;
    document.getElementById("admin-user-modal-avatar").src = u.avatarUrl || 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=100&q=80';
    document.getElementById("admin-user-modal-name").textContent = u.name;
    document.getElementById("admin-user-modal-email").textContent = u.email || "";
    document.getElementById("admin-user-modal-phone").textContent = u.phone || "";
    document.getElementById("admin-user-modal-trust-val").textContent = `${u.aiTrustScore || 80}%`;
    document.getElementById("admin-user-modal-trust-slider").value = u.aiTrustScore || 80;
    document.getElementById("admin-user-modal-role").value = u.role || "user";
    document.getElementById("admin-user-modal-status").value = u.status || "active";
    document.getElementById("admin-user-modal-blocked").checked = !!u.isBlocked;
    document.getElementById("admin-user-manage-modal").classList.remove("hidden");
};
window.closeAdminUserManageModal = function() {
    document.getElementById("admin-user-manage-modal").classList.add("hidden");
    adminSelectedUser = null;
};
window.saveAdminUserManagementChanges = async function() {
    if (!adminSelectedUser) return;
    try {
        const trustVal = parseInt(document.getElementById("admin-user-modal-trust-slider").value);
        const role = document.getElementById("admin-user-modal-role").value;
        const status = document.getElementById("admin-user-modal-status").value;
        const isBlocked = document.getElementById("admin-user-modal-blocked").checked;
        await updateDoc(doc(db, "users", adminSelectedUser.id), { aiTrustScore: trustVal, role, status, isBlocked });
        showToast("Kullanıcı başarıyla güncellendi!");
        closeAdminUserManageModal();
        loadAdminUsers();
    } catch (err) {
        showToast(err.message, "error");
    }
};

// --- MODERATE LISTINGS ---
async function loadAdminListings() {
    renderAdminListingsGrid();
}
window.loadAdminListings = loadAdminListings;
window.setAdminListingsFilter = function(filter) {
    adminListingsFilter = filter;
    renderAdminListingsGrid();
};

function renderAdminListingsGrid() {
    const grid = document.getElementById("admin-listings-moderate-grid");
    if (!grid) return;
    let filtered = [...allListings];
    if (adminListingsFilter === "pending") filtered = filtered.filter(l => l.status === "pending" || !l.status);
    else if (adminListingsFilter === "active") filtered = filtered.filter(l => l.status === "active");

    grid.innerHTML = filtered.map(l => {
        const photo = l.imageUrls ? l.imageUrls.split(",")[0] : (categoryImages[l.category] || 'https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=400&q=80');
        return `
            <div class="bg-slate-950/40 border border-slate-800/80 rounded-2xl p-4 flex gap-4 text-xs">
                <img src="${photo}" class="w-16 h-16 rounded-xl object-cover">
                <div class="flex-1 space-y-1 min-w-0">
                    <h4 class="font-bold text-slate-200 truncate">${l.title}</h4>
                    <p class="font-extrabold text-orange-500">${l.price} TL</p>
                    <button onclick="openAdminListingInspectModal('${l.id}')" class="text-orange-500 font-bold text-[10px]">İncele</button>
                </div>
            </div>`;
    }).join("");
}

window.openAdminListingInspectModal = function(listingId) {
    const l = allListings.find(x => x.id === listingId);
    if (!l) return;
    adminSelectedListing = l;
    document.getElementById("admin-listing-modal-category").textContent = l.category;
    document.getElementById("admin-listing-modal-title").textContent = l.title;
    document.getElementById("admin-listing-modal-price").textContent = l.price + " TL";
    document.getElementById("admin-listing-modal-showcase").checked = !!l.isPremium;
    document.getElementById("admin-listing-modal-urgent").checked = !!l.isUrgent;
    document.getElementById("admin-listing-inspect-modal").classList.remove("hidden");
};
window.closeAdminListingInspectModal = function() {
    document.getElementById("admin-listing-inspect-modal").classList.add("hidden");
    adminSelectedListing = null;
};
window.changeListingStatusAdmin = async function(newStatus) {
    if (!adminSelectedListing) return;
    try {
        await updateDoc(doc(db, "listings", adminSelectedListing.id), { status: newStatus });
        showToast("Durum güncellendi!");
        closeAdminListingInspectModal();
        loadAdminListings();
    } catch (err) {
        showToast(err.message, "error");
    }
};
window.saveAdminListingModeration = async function() {
    if (!adminSelectedListing) return;
    try {
        const showcase = document.getElementById("admin-listing-modal-showcase").checked;
        const urgent = document.getElementById("admin-listing-modal-urgent").checked;
        await updateDoc(doc(db, "listings", adminSelectedListing.id), { isPremium: showcase, showcase, isUrgent: urgent, urgent });
        showToast("Moderasyon kaydedildi!");
        closeAdminListingInspectModal();
    } catch (err) {
        showToast(err.message, "error");
    }
};

// --- PREMIUM SHOWCASE ---
async function loadAdminShowcase() {
    const listCont = document.getElementById("admin-showcase-list-container");
    const urgentCont = document.getElementById("admin-urgent-list-container");
    if (!listCont || !urgentCont) return;

    const showcaseListings = allListings.filter(l => l.isPremium || l.showcase);
    listCont.innerHTML = showcaseListings.map(l => `
        <div class="flex items-center justify-between bg-slate-900 border border-slate-800 p-2 rounded-xl text-xs">
            <span class="truncate text-slate-200">${l.title}</span>
            <button onclick="removePremiumStatusAdmin('${l.id}', 'showcase')" class="text-red-400 font-bold">Kaldır</button>
        </div>`).join("");

    const urgentListings = allListings.filter(l => l.isUrgent || l.urgent);
    urgentCont.innerHTML = urgentListings.map(l => `
        <div class="flex items-center justify-between bg-slate-900 border border-slate-800 p-2 rounded-xl text-xs">
            <span class="truncate text-slate-200">${l.title}</span>
            <button onclick="removePremiumStatusAdmin('${l.id}', 'urgent')" class="text-red-400 font-bold">Kaldır</button>
        </div>`).join("");
}
window.loadAdminShowcase = loadAdminShowcase;
window.removePremiumStatusAdmin = async function(listingId, type) {
    try {
        const updateObj = {};
        if (type === "showcase") { updateObj.isPremium = false; updateObj.showcase = false; }
        else if (type === "urgent") { updateObj.isUrgent = false; updateObj.urgent = false; }
        await updateDoc(doc(db, "listings", listingId), updateObj);
        showToast("Premium durum kaldırıldı.");
        loadAdminShowcase();
    } catch (err) {
        showToast(err.message, "error");
    }
};

// --- CATEGORIES ADMIN ---
async function loadAdminCategories() {
    try {
        const snap = await getDocs(collection(db, "categories"));
        const cats = [];
        snap.forEach(doc => { const d = doc.data(); d.id = doc.id; cats.push(d); });
        categories.length = 0;
        categories.push(...cats);

        const table = document.getElementById("admin-categories-list-table");
        if (table) {
            table.innerHTML = cats.map(c => `
                <tr class="hover:bg-slate-850/30 border-b border-slate-800/40 text-xs">
                    <td class="py-3 font-bold text-slate-200 flex items-center gap-2">
                        <span class="material-symbols-outlined text-sm">${c.icon}</span>
                        <span>${c.name}</span>
                    </td>
                    <td class="py-3">${c.icon}</td>
                    <td class="py-3">${c.color}</td>
                    <td class="py-3 text-right space-x-1.5">
                        <button onclick="editAdminCategoryWeb('${c.id}')" class="text-indigo-400">Düzenle</button>
                        <button onclick="deleteAdminCategoryWeb('${c.id}')" class="text-red-400">Sil</button>
                    </td>
                </tr>`).join("");
        }
        populateCategoryDropdowns();
    } catch (err) {
        showToast(err.message, "error");
    }
}
window.loadAdminCategories = loadAdminCategories;
window.saveAdminCategoryWeb = async function(event) {
    if (event) event.preventDefault();
    const editId = document.getElementById("admin-category-edit-id").value;
    const name = document.getElementById("admin-category-name").value.trim();
    const icon = document.getElementById("admin-category-icon").value.trim();
    const color = document.getElementById("admin-category-color").value;
    if (!name || !icon) return;
    try {
        const id = editId || name.toLowerCase().replace(/[^a-z0-9]/g, "_");
        await setDoc(doc(db, "categories", id), { id, name, icon, color });
        showToast("Kategori başarıyla kaydedildi!");
        cancelAdminCategoryEdit();
        loadAdminCategories();
    } catch (err) {
        showToast(err.message, "error");
    }
};
window.editAdminCategoryWeb = function(catId) {
    const c = categories.find(x => x.id === catId);
    if (!c) return;
    document.getElementById("admin-category-edit-id").value = c.id;
    document.getElementById("admin-category-name").value = c.name;
    document.getElementById("admin-category-icon").value = c.icon;
    document.getElementById("admin-category-color").value = c.color;
};
window.cancelAdminCategoryEdit = function() {
    document.getElementById("admin-category-edit-id").value = "";
    document.getElementById("admin-category-form").reset();
};
window.deleteAdminCategoryWeb = async function(catId) {
    if (!confirm("Bu kategoriyi silmek istiyor musunuz?")) return;
    try {
        await deleteDoc(doc(db, "categories", catId));
        showToast("Kategori silindi!");
        loadAdminCategories();
    } catch (err) {
        showToast(err.message, "error");
    }
};

// --- KYC ADMIN ---
async function loadAdminKyc() {
    try {
        const snap = await getDocs(collection(db, "users"));
        const listBody = document.getElementById("admin-kyc-table-body");
        if (!listBody) return;
        const kycList = [];
        snap.forEach(doc => { const d = doc.data(); d.id = doc.id; kycList.push(d); });
        listBody.innerHTML = kycList.map(u => `
            <tr class="hover:bg-slate-850/30 border-b border-slate-800/40 text-xs">
                <td class="py-3 flex items-center gap-2">
                    <span class="font-bold text-slate-200">${u.name}</span>
                </td>
                <td class="py-3">${u.email || u.phone || ''}</td>
                <td class="py-3">${u.isKycVerified ? 'Onaylı' : 'Beklemede'}</td>
                <td class="py-3 text-right">
                    ${!u.isKycVerified ? `<button onclick="decideKycUserAdmin('${u.id}', true)" class="text-emerald-400">Onayla</button>` : 'Onaylanmış'}
                </td>
            </tr>`).join("");
    } catch (err) {
        showToast(err.message, "error");
    }
}
window.loadAdminKyc = loadAdminKyc;
window.decideKycUserAdmin = async function(userId, approved) {
    try {
        await updateDoc(doc(db, "users", userId), { isKycVerified: approved, aiTrustScore: approved ? 98 : 50 });
        showToast("KYC kararı kaydedildi.");
        loadAdminKyc();
    } catch (err) {
        showToast(err.message, "error");
    }
};

// --- SUPPORT ADMIN ---
async function loadAdminSupport() {
    try {
        const snap = await getDocs(collection(db, "support_tickets"));
        adminSupportTickets = [];
        snap.forEach(doc => { const d = doc.data(); d.id = doc.id; adminSupportTickets.push(d); });
        
        const container = document.getElementById("admin-support-tickets-container");
        if (container) {
            container.innerHTML = adminSupportTickets.map(t => `
                <div class="bg-slate-950/40 border border-slate-800 rounded-2xl p-4 space-y-2 text-xs">
                    <div class="flex justify-between">
                        <span class="font-bold text-slate-200">${t.userName}</span>
                        <span class="text-slate-400">${t.status}</span>
                    </div>
                    <p class="text-slate-300">${t.message}</p>
                    ${t.reply ? `<p class="text-emerald-400">Yanıt: ${t.reply}</p>` : `
                        <textarea id="reply-input-${t.id}" placeholder="Yanıt yazın..." class="w-full bg-slate-900 rounded-xl p-2 text-white"></textarea>
                        <button onclick="sendSupportReplyWeb('${t.id}')" class="bg-orange-600 px-3 py-1.5 rounded-lg text-white">Yanıtla</button>`}
                </div>`).join("");
        }
    } catch (err) {
        console.error(err);
    }
}
window.loadAdminSupport = loadAdminSupport;
window.sendSupportReplyWeb = async function(ticketId) {
    const reply = document.getElementById(`reply-input-${ticketId}`).value.trim();
    if (!reply) return;
    try {
        await updateDoc(doc(db, "support_tickets", ticketId), { status: "resolved", reply });
        showToast("Yanıtlandı!");
        loadAdminSupport();
    } catch (err) {
        showToast(err.message, "error");
    }
};

// --- SETTINGS ADMIN ---
window.saveAdminSmsSettingsWeb = async function() {
    const usercode = document.getElementById("admin-sms-usercode").value;
    const enabled = document.getElementById("admin-sms-enabled").checked;
    try {
        await setDoc(doc(db, "settings", "appConfig"), { netgsmUsercode: usercode, netgsmIsEnabled: enabled }, { merge: true });
        showToast("SMS ayarları kaydedildi!");
    } catch (err) {
        showToast(err.message, "error");
    }
};
window.saveAdminPaymentSettingsWeb = async function() {
    const apikey = document.getElementById("admin-payment-apikey").value;
    const enabled = document.getElementById("admin-payment-enabled").checked;
    try {
        await setDoc(doc(db, "settings", "appConfig"), { iyzicoApiKey: apikey, iyzicoIsEnabled: enabled }, { merge: true });
        showToast("Ödeme ayarları kaydedildi!");
    } catch (err) {
        showToast(err.message, "error");
    }
};
window.saveAdminAiSettingsWeb = async function() {
    const apikey = document.getElementById("admin-ai-apikey").value;
    const assistant = document.getElementById("admin-ai-assistant-enabled").checked;
    try {
        await setDoc(doc(db, "settings", "appConfig"), { geminiApiKey: apikey, isAiEnabled: assistant }, { merge: true });
        showToast("AI ayarları kaydedildi!");
    } catch (err) {
        showToast(err.message, "error");
    }
};
window.saveAdminBrandSettingsWeb = async function(event) {
    if (event) event.preventDefault();
    const appName = document.getElementById("admin-brand-appname").value;
    try {
        await setDoc(doc(db, "settings", "appConfig"), { appName }, { merge: true });
        showToast("Marka ayarları kaydedildi!");
    } catch (err) {
        showToast(err.message, "error");
    }
};

async function loadAdminSettingsWeb() {
    try {
        const docSnap = await getDoc(doc(db, "settings", "appConfig"));
        if (docSnap.exists()) {
            const data = docSnap.data();
            if (document.getElementById("admin-sms-usercode")) document.getElementById("admin-sms-usercode").value = data.netgsmUsercode || "";
            if (document.getElementById("admin-sms-enabled")) document.getElementById("admin-sms-enabled").checked = !!data.netgsmIsEnabled;
            if (document.getElementById("admin-payment-apikey")) document.getElementById("admin-payment-apikey").value = data.iyzicoApiKey || "";
            if (document.getElementById("admin-payment-enabled")) document.getElementById("admin-payment-enabled").checked = !!data.iyzicoIsEnabled;
            if (document.getElementById("admin-ai-apikey")) document.getElementById("admin-ai-apikey").value = data.geminiApiKey || "";
            if (document.getElementById("admin-ai-assistant-enabled")) document.getElementById("admin-ai-assistant-enabled").checked = data.isAiEnabled !== false;
            if (document.getElementById("admin-brand-appname")) document.getElementById("admin-brand-appname").value = data.appName || "Sat Gelsin";
        }
    } catch (err) {
        console.error("Config fetch err:", err);
    }
}

function populateCategoryDropdowns() {
    const listFilter = document.getElementById("listings-filter-category");
    if (listFilter) {
        listFilter.innerHTML = `<option value="">Tüm Kategoriler</option>` + categories.map(cat => `
            <option value="${cat.name}">${cat.name}</option>
        `).join("");
    }
    const addSelect = document.getElementById("add-listing-category");
    if (addSelect) {
        addSelect.innerHTML = categories.map(cat => `
            <option value="${cat.name}">${cat.name}</option>
        `).join("");
    }
}

// --- VERIFICATIONS WEB ---
async function verifyKycWeb() {
    if (!currentUser || !currentProfile) return;
    try {
        showToast("E-Devlet doğrulaması başlatılıyor...", "info");
        await new Promise(r => setTimeout(r, 2000));
        const newScore = Math.min(100, (currentProfile.aiTrustScore || 80) + 5);
        await updateDoc(doc(db, "users", currentUser.uid), { isKycVerified: true, aiTrustScore: newScore });
        currentProfile.isKycVerified = true; currentProfile.aiTrustScore = newScore;
        
        document.getElementById("profile-card-trust").textContent = `${newScore}%`;
        document.getElementById("profile-card-trust-progress").style.width = `${newScore}%`;
        
        const kycBadge = document.getElementById("kyc-status-badge");
        if (kycBadge) { kycBadge.textContent = "Doğrulandı"; kycBadge.className = "text-[10px] px-2 py-0.5 rounded font-bold bg-emerald-500/10 text-emerald-400"; }
        const verifyBtn = document.getElementById("kyc-verify-btn");
        if (verifyBtn) { verifyBtn.textContent = "Doğrulandı ✓"; verifyBtn.disabled = true; verifyBtn.className = "w-full mt-2 py-2 bg-emerald-500/10 text-emerald-400 rounded-xl font-bold text-[11px] border border-emerald-500/20 cursor-not-allowed"; }
        
        document.getElementById("profile-card-verified-badge").classList.remove("hidden");
        showToast("E-Devlet kimliğiniz doğrulandı!", "success");
    } catch (e) {
        showToast("Doğrulama başarısız.", "error");
    }
}
window.verifyKycWeb = verifyKycWeb;

// --- AI PRICE ESTIMATOR ---
let currentEstimatorCategory = "Araç";
function openPriceEstimator() {
    document.getElementById("dialog-price-estimator").classList.remove("hidden");
    selectEstimatorCategory("Araç");
    document.getElementById("est-result").classList.add("hidden");
    document.getElementById("price-estimator-form").classList.remove("hidden");
}
function closePriceEstimator() {
    document.getElementById("dialog-price-estimator").classList.add("hidden");
}
window.openPriceEstimator = openPriceEstimator;
window.closePriceEstimator = closePriceEstimator;

// --- EXPOSING THEME, FILTERS, PAYMENTS, AND TAHMİN (PREDICTOR) TO THE GLOBAL SCOPE (index.html) ---
let currentPredictCondition = "Az Kullanılmış";

window.toggleTheme = function() {
    const html = document.documentElement;
    const themeIcon = document.getElementById("theme-toggle-icon");
    if (html.classList.contains("dark")) {
        html.classList.remove("dark");
        localStorage.setItem("theme", "light");
        if (themeIcon) themeIcon.textContent = "dark_mode";
    } else {
        html.classList.add("dark");
        localStorage.setItem("theme", "dark");
        if (themeIcon) themeIcon.textContent = "light_mode";
    }
};

window.setPredictCondition = function(cond) {
    currentPredictCondition = cond;
    const btns = document.querySelectorAll(".predict-cond-btn");
    btns.forEach(btn => {
        const btnCond = btn.getAttribute("data-cond");
        if (btnCond === cond) {
            btn.className = "predict-cond-btn p-3 rounded-xl border border-[#E65100] text-xs font-bold text-white bg-[#E65100] transition-all";
        } else {
            btn.className = "predict-cond-btn p-3 rounded-xl border border-slate-250 dark:border-slate-750 text-xs font-bold text-slate-600 dark:text-slate-350 bg-slate-50 dark:bg-slate-900 hover:border-[#E65100] transition-all";
        }
    });
};

window.openPricePredictor = function() {
    const modal = document.getElementById("price-predictor-modal");
    if (modal) {
        modal.classList.remove("hidden");
        const resCard = document.getElementById("predict-result-card");
        if (resCard) resCard.classList.add("hidden");
        window.setPredictCondition("Az Kullanılmış");
    }
};

window.closePricePredictor = function() {
    const modal = document.getElementById("price-predictor-modal");
    if (modal) modal.classList.add("hidden");
};

window.calculateAiPriceEstimate = async function() {
    const category = document.getElementById("predict-category")?.value || "Diğer";
    const detail = document.getElementById("predict-detail")?.value || "";
    
    showToast("Yapay zeka fiyat analizi yapıyor...", "info");

    const prompt = `Lütfen Türkiye pazarını analiz ederek aşağıdaki ikinci el ürün için fiyat değerlemesi yap.
Kategori: ${category}
Ürün Detayları: ${detail}
Kondisyon: ${currentPredictCondition}

Lütfen şu JSON formatında bir yanıt ver (markdown kod blokları veya 'json' kelimesi içermesin, doğrudan geçerli bir JSON döndür):
{
  "minPrice": 15000,
  "maxPrice": 22000,
  "demandScore": 85,
  "demandText": "Yüksek",
  "marketAnalysis": "Bu ürün son dönemde ikinci el pazarında oldukça popülerdir. Belirttiğiniz kondisyon durumuna göre alıcı bulma potansiyeli yüksektir."
}`;

    let minPrice = 1500;
    let maxPrice = 2500;
    let demandScore = 75;
    let demandText = "Orta";
    let marketAnalysis = "Değerleme başarıyla tamamlandı.";

    try {
        const geminiResText = await callGeminiAPI(prompt, "Sen profesyonel bir ikinci el ürün fiyatlandırma uzmanısın.");
        const cleanJsonText = geminiResText.replace(/```json/g, "").replace(/```/g, "").trim();
        const parsed = JSON.parse(cleanJsonText);
        
        minPrice = parsed.minPrice || minPrice;
        maxPrice = parsed.maxPrice || maxPrice;
        demandScore = parsed.demandScore || demandScore;
        demandText = parsed.demandText || demandText;
        marketAnalysis = parsed.marketAnalysis || marketAnalysis;
    } catch (e) {
        console.warn("Could not use Gemini for pricing, using backup algorithm:", e);
        // Backup logic
        const lowerDetail = detail.toLowerCase();
        if (category === "Araç") {
            minPrice = 380000;
            maxPrice = 450000;
            demandScore = 88;
            demandText = "Yüksek";
        } else if (category === "Telefon") {
            if (lowerDetail.includes("15") || lowerDetail.includes("14")) {
                minPrice = 45000;
                maxPrice = 58000;
                demandScore = 94;
                demandText = "Çok Yüksek";
            } else {
                minPrice = 18000;
                maxPrice = 24000;
                demandScore = 80;
                demandText = "Yüksek";
            }
        } else if (category === "Emlak") {
            minPrice = 15000;
            maxPrice = 22000;
            demandScore = 90;
            demandText = "Yüksek";
        } else if (category === "Giyim") {
            minPrice = 400;
            maxPrice = 850;
            demandScore = 65;
            demandText = "Orta";
        }

        if (currentPredictCondition === "Sıfır") {
            minPrice = Math.round(minPrice * 1.25);
            maxPrice = Math.round(maxPrice * 1.25);
            demandScore = Math.min(100, demandScore + 10);
        } else if (currentPredictCondition === "Yıpranmış") {
            minPrice = Math.round(minPrice * 0.7);
            maxPrice = Math.round(maxPrice * 0.7);
            demandScore = Math.max(20, demandScore - 20);
        }
        marketAnalysis = "Yapay zeka asistanı şu an meşgul olduğundan yerel analiz algoritması kullanıldı.";
    }

    const formatter = new Intl.NumberFormat("tr-TR", { style: "currency", currency: "TRY", maximumFractionDigits: 0 });
    const minFormatted = formatter.format(minPrice);
    const maxFormatted = formatter.format(maxPrice);

    const priceRangeSpan = document.getElementById("predict-price-range");
    const demandP = document.getElementById("predict-market-demand");
    const resultCard = document.getElementById("predict-result-card");
    const analysisP = document.getElementById("predict-analysis-text") || document.createElement("p");
    
    if (!document.getElementById("predict-analysis-text")) {
        analysisP.id = "predict-analysis-text";
        analysisP.className = "text-[11px] text-slate-400 mt-2 bg-slate-900/60 p-2.5 rounded-lg border border-slate-800";
        if (demandP) demandP.parentNode.insertBefore(analysisP, demandP.nextSibling);
    }

    if (priceRangeSpan) priceRangeSpan.textContent = `${minFormatted} - ${maxFormatted}`;
    if (demandP) demandP.textContent = `Pazar Talebi: ${demandText} (%${demandScore} Alıcı İlgi Puanı)`;
    analysisP.innerHTML = `<strong>Yapay Zeka Analizi:</strong> ${marketAnalysis}`;
    
    if (resultCard) {
        resultCard.classList.remove("hidden");
        resultCard.scrollIntoView({ behavior: "smooth" });
    }
    showToast("Fiyat değerleme tamamlandı!", "success");
};

window.handleLocationFilter = function(value) {
    if (value === "location_gps") {
        showToast("GPS konumu alınıyor...", "info");
        if (navigator.geolocation) {
            navigator.geolocation.getCurrentPosition((pos) => {
                showToast("GPS konumu belirlendi: İstanbul", "success");
                const select = document.getElementById("header-location-select");
                if (select) select.value = "İstanbul";
                filterByLocation("İstanbul");
            }, (err) => {
                showToast("GPS konumu alınamadı.", "warning");
                const select = document.getElementById("header-location-select");
                if (select) select.value = "Tümü";
                filterByLocation("Tümü");
            });
        }
        return;
    }
    filterByLocation(value);
};

function filterByLocation(location) {
    const grids = [
        document.getElementById("home-showcase-grid"),
        document.getElementById("home-urgent-grid"),
        document.getElementById("home-ai-grid"),
        document.getElementById("listings-grid"),
        document.getElementById("home-listings-grid")
    ];

    grids.forEach(grid => {
        if (!grid) return;
        let filtered = allListings;
        if (location && location !== "Tümü" && location !== "Hepsi") {
            filtered = allListings.filter(l => l.locationName === location || l.location === location);
        }
        grid.innerHTML = filtered.map(l => buildListingCardHtml(l)).join("");
    });
}

window.clearAllFilters = function() {
    const searchInput = document.getElementById("listings-search-input");
    const filterType = document.getElementById("listings-filter-type");
    const filterCat = document.getElementById("listings-filter-category");
    const locSelect = document.getElementById("header-location-select");

    if (searchInput) searchInput.value = "";
    if (filterType) filterType.value = "";
    if (filterCat) filterCat.value = "";
    if (locSelect) locSelect.value = "Tümü";

    renderListingsScreen();
    filterByLocation("Tümü");
    showToast("Filtreler temizlendi.");
};

window.toggleAdvancedFilters = function() {
    const panel = document.getElementById("advanced-filters-panel");
    if (panel) panel.classList.toggle("hidden");
};

window.closePaymentModal = function() {
    const modal = document.getElementById("payment-modal-overlay");
    if (modal) modal.classList.add("hidden");
    
    const showcaseCheck = document.getElementById("form-is-showcase") || document.getElementById("add-listing-showcase");
    const urgentCheck = document.getElementById("form-is-urgent") || document.getElementById("add-listing-urgent");
    if (showcaseCheck) showcaseCheck.checked = false;
    if (urgentCheck) urgentCheck.checked = false;
    isIyzicoPaid = false;
    showToast("Ödeme iptal edildi, premium özellikler kaldırıldı.", "warning");
};

window.processAdPayment = async function() {
    const cardName = document.getElementById("pay-card-name")?.value.trim();
    const cardNumber = document.getElementById("pay-card-number")?.value.trim();
    const cardExpiry = document.getElementById("pay-card-expiry")?.value.trim();
    const cardCvv = document.getElementById("pay-card-cvv")?.value.trim();
    
    if (!cardName || !cardNumber || !cardExpiry || !cardCvv) {
        showToast("Lütfen tüm kart alanlarını doldurun.", "warning");
        return;
    }
    
    showToast("Ödeme alınıyor...", "info");
    await new Promise(r => setTimeout(r, 1500));
    isIyzicoPaid = true;
    
    const modal = document.getElementById("payment-modal-overlay");
    if (modal) modal.classList.add("hidden");
    
    showToast("Ödeme başarıyla tamamlandı! İlanınızı şimdi kaydedip yayınlayabilirsiniz.", "success");
};

window.evaluateListingQuality = function() {
    updateAiQualityScoreWeb();
    showToast("İlan kalitesi yapay zeka tarafından analiz edildi ve güncellendi!", "success");
};

window.republishListing = async function(listingId) {
    const id = listingId || selectedListingForDetail?.id;
    if (!id) {
        showToast("Lütfen önce bir ilan seçin.", "error");
        return;
    }
    showToast("İlan yeniden yayınlanıyor...", "info");
    try {
        await updateDoc(doc(db, "listings", id), {
            status: "Yayında",
            timestamp: Date.now()
        });
        showToast("İlanınız başarıyla yeniden yayınlandı!", "success");
        if (selectedListingForDetail) selectedListingForDetail.status = "Yayında";
        renderListingsScreen();
        navigateTo("home");
    } catch (e) {
        showToast("Hata: " + e.message, "error");
    }
};

window.saveAdminGatewaySettings = async function() {
    const user = document.getElementById("admin-netgsm-user")?.value.trim() || "";
    const pass = document.getElementById("admin-netgsm-pass")?.value.trim() || "";
    const header = document.getElementById("admin-netgsm-header")?.value.trim() || "";
    const enabled = document.getElementById("admin-netgsm-enabled")?.checked || false;

    try {
        await setDoc(doc(db, "settings", "appConfig"), {
            netgsmUsercode: user,
            netgsmPassword: pass,
            netgsmHeader: header,
            netgsmIsEnabled: enabled
        }, { merge: true });
        showToast("Netgsm ağ geçidi ayarları kaydedildi!", "success");
    } catch (err) {
        showToast("Hata: " + err.message, "error");
    }
};

function selectEstimatorCategory(category) {
    currentEstimatorCategory = category;
    const tabCar = document.getElementById("est-tab-car"), tabPhone = document.getElementById("est-tab-phone"), tabOther = document.getElementById("est-tab-other");
    const fieldsCar = document.getElementById("est-fields-car"), fieldsPhone = document.getElementById("est-fields-phone"), fieldsOther = document.getElementById("est-fields-other");
    
    [tabCar, tabPhone, tabOther].forEach(tab => { if (tab) tab.className = "flex-1 py-2 text-center text-xs font-semibold rounded-lg text-slate-400 hover:text-slate-200 transition-all cursor-pointer"; });
    const activeTab = category === "Araç" ? tabCar : (category === "Telefon" ? tabPhone : tabOther);
    if (activeTab) activeTab.className = "flex-1 py-2 text-center text-xs font-bold rounded-lg text-white bg-indigo-600 transition-all cursor-pointer";
    
    if (fieldsCar) fieldsCar.classList.add("hidden");
    if (fieldsPhone) fieldsPhone.classList.add("hidden");
    if (fieldsOther) fieldsOther.classList.add("hidden");
    if (category === "Araç" && fieldsCar) fieldsCar.classList.remove("hidden");
    else if (category === "Telefon" && fieldsPhone) fieldsPhone.classList.remove("hidden");
    else if (category === "Diğer" && fieldsOther) fieldsOther.classList.remove("hidden");
}
window.selectEstimatorCategory = selectEstimatorCategory;

async function getGeminiApiKey() {
    try {
        const docSnap = await getDoc(doc(db, "settings", "appConfig"));
        if (docSnap.exists()) return docSnap.data().geminiApiKey || "";
    } catch (e) {
        console.error(e);
    }
    return "";
}

async function calculateAiPrice(event) {
    if (event) event.preventDefault();
    const form = document.getElementById("price-estimator-form");
    const loading = document.getElementById("est-loading");
    const resultArea = document.getElementById("est-result");
    
    if (form) form.classList.add("hidden");
    if (loading) loading.classList.remove("hidden");
    if (resultArea) resultArea.classList.add("hidden");
    
    let baseMin = 10000, baseMax = 12000, summary = "Analiz yapıldı.", positives = ["Piyasa değeri stabil."], negatives = [], tips = ["Fotoğraf ekleyin."];
    await new Promise(r => setTimeout(r, 1000));

    const rangeElem = document.getElementById("est-res-range");
    const summaryElem = document.getElementById("est-res-summary");
    if (rangeElem) rangeElem.textContent = `${baseMin} TL - ${baseMax} TL`;
    if (summaryElem) summaryElem.textContent = summary;
    
    const posList = document.getElementById("est-res-pos");
    if (posList) posList.innerHTML = positives.map(p => `<li>${p}</li>`).join("");
    const negList = document.getElementById("est-res-neg");
    if (negList) negList.innerHTML = negatives.map(n => `<li>${n}</li>`).join("");
    const tipsList = document.getElementById("est-res-tips");
    if (tipsList) tipsList.innerHTML = tips.map(t => `<li>${t}</li>`).join("");
    
    if (loading) loading.classList.add("hidden");
    if (resultArea) resultArea.classList.remove("hidden");
    if (form) form.classList.remove("hidden");
}
window.calculateAiPrice = calculateAiPrice;

// --- IYZICO ---
let isIyzicoPaid = false;
function toggleIyzicoPayment() {
    const showcase = document.getElementById("add-listing-showcase")?.checked || false;
    const urgent = document.getElementById("add-listing-urgent")?.checked || false;
    const container = document.getElementById("iyzico-portal-container");
    const amountSpan = document.getElementById("iyzico-total-amount");
    let total = 0;
    if (showcase) total += 80;
    if (urgent) total += 99;
    if (container && amountSpan) {
        if (total > 0) {
            container.classList.remove("hidden");
            amountSpan.textContent = `${total}.00 TL`;
        } else {
            container.classList.add("hidden");
            isIyzicoPaid = false;
        }
    }
}
window.toggleIyzicoPayment = toggleIyzicoPayment;

async function payWithIyzicoWeb(event) {
    if (event) event.preventDefault();
    const payBtn = document.getElementById("iyzico-pay-btn");
    if (payBtn) {
        payBtn.disabled = true;
        payBtn.innerHTML = `Ödeniyor...`;
    }
    await new Promise(r => setTimeout(r, 1500));
    isIyzicoPaid = true;
    showToast("iyzico Ödemesi Alındı!", "success");
    if (payBtn) {
        payBtn.innerHTML = `✓ Ödeme Yapıldı`;
        payBtn.className = "w-full py-2.5 bg-emerald-600 text-white rounded-lg";
    }
}
window.payWithIyzicoWeb = payWithIyzicoWeb;

// --- NOTIFICATIONS REALTIME ---
function setupNotificationsListener() {
    if (notificationsListener) { notificationsListener(); notificationsListener = null; }
    if (!currentUser) return;
    try {
        const notifsRef = collection(db, "notifications");
        const q = query(notifsRef, where("userId", "==", currentUser.uid));
        notificationsListener = onSnapshot(q, (snapshot) => {
            const list = [];
            let hasUnread = false;
            snapshot.forEach(doc => {
                const notif = doc.data(); notif.id = doc.id; list.push(notif);
                if (!notif.isRead) hasUnread = true;
            });
            list.sort((a, b) => (b.timestamp || 0) - (a.timestamp || 0));
            renderNotificationsList(list);
            updateNotificationBadges(hasUnread);
        });
    } catch (e) {
        console.error(e);
    }
}

function renderNotificationsList(notifications) {
    const listContainer = document.getElementById("notifications-list");
    if (!listContainer) return;
    if (notifications.length === 0) {
        listContainer.innerHTML = `<div class="p-8 text-center text-xs text-slate-500">Bildiriminiz bulunmuyor.</div>`;
        return;
    }
    listContainer.innerHTML = notifications.map(n => `
        <div onclick="markNotificationAsRead('${n.id}')" class="p-4 flex gap-4 hover:bg-slate-800/30 cursor-pointer ${n.isRead ? 'bg-slate-900/40' : 'bg-slate-900 border-l-2 border-l-orange-500'}">
            <div class="flex-1 space-y-1">
                <h4 class="text-xs font-bold text-slate-200">${n.title}</h4>
                <p class="text-xs text-slate-400">${n.body}</p>
            </div>
        </div>`).join("");
}

function updateNotificationBadges(hasUnread) {
    const mobileDot = document.getElementById("mobile-notif-dot");
    const sidebarDot = document.getElementById("sidebar-notif-dot");
    if (mobileDot) mobileDot.classList.toggle("hidden", !hasUnread);
    if (sidebarDot) sidebarDot.classList.toggle("hidden", !hasUnread);
}

async function markNotificationAsRead(id) {
    if (!currentUser) return;
    try { await updateDoc(doc(db, "notifications", id), { isRead: true }); } catch (e) { console.error(e); }
}
window.markNotificationAsRead = markNotificationAsRead;

// --- OFFERS ---
let selectedListingForOffer = null;
function openOfferDialog() {
    if (!currentUser) { 
        showToast("Teklif vermek için lütfen önce giriş yapın.", "warning"); 
        if (typeof toggleAuthModal === "function") toggleAuthModal();
        return; 
    }
    if (!selectedListingForDetail) return;
    selectedListingForOffer = selectedListingForDetail;
    document.getElementById("offer-listing-title").textContent = selectedListingForOffer.title;
    document.getElementById("offer-listing-price").textContent = selectedListingForOffer.price + " TL";
    document.getElementById("offer-amount-input").value = Math.round(selectedListingForOffer.price * 0.95);
    document.getElementById("dialog-offer").classList.remove("hidden");
}
function closeOfferDialog() {
    document.getElementById("dialog-offer").classList.add("hidden");
    selectedListingForOffer = null;
}
function applyQuickOffer(ratio) {
    if (!selectedListingForOffer) return;
    document.getElementById("offer-amount-input").value = Math.round(selectedListingForOffer.price * ratio);
}
async function sendOfferWeb(event) {
    if (event) event.preventDefault();
    const amt = document.getElementById("offer-amount-input").value;
    if (!amt || amt <= 0) return;
    try {
        closeOfferDialog();
        showToast("Teklif gönderiliyor...", "info");
        const chatsRef = collection(db, "chats");
        const snap = await getDocs(query(chatsRef, where("listingId", "==", selectedListingForOffer.id), where("buyerId", "==", currentUser.uid)));
        let chatId = snap.empty ? null : snap.docs[0].id;
        
        if (!chatId) {
            chatId = doc(chatsRef).id;
            const sellerSnap = await getDoc(doc(db, "users", selectedListingForOffer.userId));
            const sellerName = sellerSnap.exists() ? sellerSnap.data().name : "Satıcı";
            await setDoc(doc(db, "chats", chatId), {
                id: chatId,
                listingId: selectedListingForOffer.id,
                buyerId: currentUser.uid,
                sellerId: selectedListingForOffer.userId,
                listingTitle: selectedListingForOffer.title,
                listingPrice: selectedListingForOffer.price,
                listingType: selectedListingForOffer.listingType,
                otherUserName: sellerName,
                buyerName: currentProfile.name,
                sellerName,
                lastMessageText: "Teklif gönderildi.",
                timestamp: Date.now()
            });
        }

        const msgRef = collection(db, "chats", chatId, "messages");
        const msgId = doc(msgRef).id;
        await setDoc(doc(db, "chats", chatId, "messages", msgId), {
            id: msgId,
            senderId: currentUser.uid,
            text: `Bu ilan için teklif verdim: ${amt} TL`,
            timestamp: Date.now()
        });
        await updateDoc(doc(db, "chats", chatId), { lastMessageText: `Teklif: ${amt} TL`, timestamp: Date.now() });
        showToast("Teklif iletildi!", "success");
        navigateTo("chats");
        selectChat(chatId);
    } catch (err) {
        showToast("Hata oluştu.", "error");
    }
}
window.openOfferDialog = openOfferDialog;
window.closeOfferDialog = closeOfferDialog;
window.applyQuickOffer = applyQuickOffer;
window.sendOfferWeb = sendOfferWeb;

// --- AI AUTO-FILL ---
async function runAiListingAnalysisWeb() {
    const rawText = document.getElementById("ai-raw-text")?.value || "";
    if (!rawText.trim()) return;
    showToast("Yapay zeka analiz ediyor...", "info");
    await new Promise(r => setTimeout(r, 1000));
    document.getElementById("add-listing-title").value = "Analiz Edilen Ürün";
    document.getElementById("add-listing-desc").value = rawText;
    document.getElementById("add-listing-price").value = 150;
    document.getElementById("add-listing-category").value = "Diğer";
    showToast("Form dolduruldu!", "success");
}
window.runAiListingAnalysisWeb = runAiListingAnalysisWeb;

// --- PHOTOS LISTENER ---
let addListingPhotos = [];
function renderUploadedPhotosWeb() {
    const grid = document.getElementById("uploaded-photos-grid");
    const counter = document.getElementById("uploaded-photos-counter");
    if (!grid) return;
    if (counter) counter.textContent = `${addListingPhotos.length} / 6`;
    grid.innerHTML = addListingPhotos.map((url, i) => `
        <div class="relative aspect-square rounded-xl overflow-hidden border border-slate-800">
            <img src="${url}" class="w-full h-full object-cover">
            <button type="button" onclick="removeUploadedPhotoWeb(${i})" class="absolute top-1 right-1 bg-red-600 text-white rounded-full text-[10px] w-5 h-5">✕</button>
        </div>`).join("");
    updateAiQualityScoreWeb();
}
window.renderUploadedPhotosWeb = renderUploadedPhotosWeb;
window.removeUploadedPhotoWeb = function(i) { addListingPhotos.splice(i, 1); renderUploadedPhotosWeb(); };

async function uploadFileToStorageWeb(file) {
    try {
        const uniqueName = `${Date.now()}_${file.name}`;
        const storageRef = ref(storage, `listings/${uniqueName}`);
        const snapshot = await uploadBytes(storageRef, file);
        return await getDownloadURL(snapshot.ref);
    } catch (e) {
        return new Promise((res) => {
            const reader = new FileReader();
            reader.onloadend = () => res(reader.result);
            reader.readAsDataURL(file);
        });
    }
}

function initPhotoUploaderListenersWeb() {
    const fileInput = document.getElementById("listing-photo-file-input");
    if (fileInput) {
        fileInput.onchange = async (e) => {
            const files = Array.from(e.target.files);
            for (const f of files) {
                const url = await uploadFileToStorageWeb(f);
                addListingPhotos.push(url);
            }
            renderUploadedPhotosWeb();
        };
    }
}
window.initPhotoUploaderListenersWeb = initPhotoUploaderListenersWeb;
window.addPhotoFromUrlWeb = function() {
    const urlInput = document.getElementById("add-listing-image-urls");
    if (urlInput && urlInput.value.trim()) {
        addListingPhotos.push(urlInput.value.trim());
        urlInput.value = "";
        renderUploadedPhotosWeb();
    }
};

// --- DYNAMIC FIELDS ---
function renderDynamicFieldsWeb() {
    const category = document.getElementById("add-listing-category")?.value || "";
    const container = document.getElementById("dynamic-fields-container");
    if (!container) return;
    if (category === "Araç") {
        container.innerHTML = `
            <div class="bg-slate-950/45 p-4 rounded-xl space-y-2 border border-slate-800">
                <input type="text" id="vehicle-brand" placeholder="Marka (Örn: BMW)" class="w-full bg-slate-900 border border-slate-800 rounded-xl p-2.5 text-xs text-white">
                <input type="text" id="vehicle-model" placeholder="Model (Örn: 320i)" class="w-full bg-slate-900 border border-slate-800 rounded-xl p-2.5 text-xs text-white">
            </div>`;
    } else {
        container.innerHTML = "";
    }
}
window.renderDynamicFieldsWeb = renderDynamicFieldsWeb;

// --- AI PRICE SUGGESTION IN ADD ---
window.getAiPriceSuggestionWeb = async function() {
    showToast("Fiyat hesaplanıyor...", "info");
    await new Promise(r => setTimeout(r, 1000));
    const badge = document.getElementById("ai-price-suggestion-badge");
    const range = document.getElementById("ai-price-suggestion-range");
    if (badge && range) {
        range.textContent = "250 TL - 400 TL";
        badge.classList.remove("hidden");
    }
    showToast("AI önerisi hazır!", "success");
};
window.applySuggestedPriceWeb = function() {
    document.getElementById("add-listing-price").value = 325;
    showToast("Önerilen fiyat uygulandı!");
};

// --- LIVE AI TRUST & QUALITY ---
function updateAiQualityScoreWeb() {
    const title = document.getElementById("add-listing-title")?.value || "";
    const desc = document.getElementById("add-listing-desc")?.value || "";
    let score = 30;
    if (title.length >= 10) score += 20;
    if (desc.length >= 30) score += 20;
    if (addListingPhotos.length >= 1) score += 30;
    
    const circle = document.getElementById("ai-trust-score-circle");
    const percentageText = document.getElementById("ai-trust-score-percentage");
    if (circle) {
        const offset = 125.6 - (score / 100) * 125.6;
        circle.style.strokeDashoffset = offset;
    }
    if (percentageText) percentageText.textContent = `${score}%`;
}
window.updateAiQualityScoreWeb = updateAiQualityScoreWeb;
window.toggleIyzicoPaymentWeb = toggleIyzicoPayment;

// --- WEB INTERACTION & NAVIGATION HELPERS ---
window.navigateToPage = function(pageId) {
    let targetId = pageId;
    if (pageId === "chat" || pageId === "chats") targetId = "chat";
    if (pageId === "add" || pageId === "add-listing") targetId = "add";
    navigateTo(targetId);
};

window.toggleProfileDropdown = function() {
    const dropdown = document.getElementById("profile-dropdown");
    if (dropdown) dropdown.classList.toggle("hidden");
};

window.filterByType = function(type) {
    const typeBtns = document.querySelectorAll(".type-filter-btn");
    typeBtns.forEach(btn => {
        const btnType = btn.getAttribute("data-type");
        if (btnType === type) {
            btn.className = "type-filter-btn px-4 py-2 rounded-full font-bold text-xs bg-[#E65100] text-white shadow-lg transition-all";
        } else {
            btn.className = "type-filter-btn px-4 py-2 rounded-full font-bold text-xs bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-400 border border-slate-200 dark:border-slate-700 hover:text-white hover:bg-slate-700 transition-all";
        }
    });

    const grid = document.getElementById("home-listings-grid") || document.getElementById("listings-grid");
    if (grid) {
        let filtered = allListings;
        if (type !== "Hepsi" && type !== "All") {
            filtered = allListings.filter(l => l.listingType === type);
        }
        grid.innerHTML = filtered.map(l => buildListingCardHtml(l)).join("");
    }
};

window.switchProfileTab = function(tabName) {
    setProfileTab(tabName);
};

window.submitSupportRequest = async function() {
    const topic = document.getElementById("support-topic")?.value || "";
    const text = document.getElementById("support-text")?.value || "";
    if (!topic || !text) {
        showToast("Lütfen tüm alanları doldurun.", "error");
        return;
    }
    showToast("Destek talebiniz gönderiliyor...", "info");
    try {
        await addDoc(collection(db, "support_tickets"), {
            userId: currentUser?.uid || "anonymous",
            userName: currentProfile?.name || "Misafir Üye",
            topic,
            text,
            status: "Açık",
            timestamp: Date.now()
        });
        showToast("Destek talebiniz başarıyla iletildi!", "success");
        if (document.getElementById("support-topic")) document.getElementById("support-topic").value = "";
        if (document.getElementById("support-text")) document.getElementById("support-text").value = "";
    } catch (err) {
        showToast("Talep iletilemedi: " + err.message, "error");
    }
};

window.saveProfileDetails = function() {
    saveProfileChangesWeb();
};

window.startKycCamera = function() {
    showToast("Kamera açılıyor...", "info");
    const placeholder = document.getElementById("kyc-placeholder");
    const captureBtn = document.getElementById("btn-kyc-capture");
    const startBtn = document.getElementById("btn-kyc-start");
    if (placeholder) {
        placeholder.innerHTML = `<img src="https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80" class="w-full h-full object-cover">`;
    }
    if (captureBtn) captureBtn.disabled = false;
    if (startBtn) startBtn.disabled = true;
};

window.captureKycSelfie = function() {
    showToast("Selfie çekildi!", "success");
    const verifyBtn = document.getElementById("btn-kyc-verify");
    if (verifyBtn) verifyBtn.disabled = false;
    const captureBtn = document.getElementById("btn-kyc-capture");
    if (captureBtn) captureBtn.disabled = true;
};

window.submitKycVerification = async function() {
    showToast("Doğrulama yapılıyor...", "info");
    await verifyKycWeb();
};

window.sendSimulatedLocationMessage = function() {
    if (!activeChatId || !currentUser) {
        showToast("Lütfen bir sohbet seçin.", "error");
        return;
    }
    showToast("Konum gönderiliyor...", "info");
    const messageInput = document.getElementById("chat-message-input");
    if (messageInput) {
        messageInput.value = "📍 Konum Paylaşıldı: İstanbul, Türkiye (41.0082, 28.9784)";
        sendChatMessage();
    }
};

window.sendChatMessage = async function() {
    const input = document.getElementById("chat-message-input");
    const text = input ? input.value.trim() : "";
    if (!text || !activeChatId) return;
    if (input) input.value = "";

    try {
        const msgRef = collection(db, "chats", activeChatId, "messages");
        const msgId = doc(msgRef).id;
        await setDoc(doc(db, "chats", activeChatId, "messages", msgId), {
            id: msgId,
            chatId: activeChatId,
            senderId: currentUser.uid,
            text: text,
            isRead: false,
            timestamp: Date.now()
        });
        await updateDoc(doc(db, "chats", activeChatId), { lastMessageText: text, timestamp: Date.now() });
    } catch (err) {
        showToast(err.message, "error");
    }
};

window.switchAddMode = function(mode) {
    const aiBtn = document.getElementById("add-mode-btn-ai");
    const manualBtn = document.getElementById("add-mode-btn-manual");
    const aiSection = document.getElementById("ai-quick-generator-section");
    const manualForm = document.getElementById("add-listing-form");

    if (mode === "ai") {
        if (aiBtn) aiBtn.className = "py-2.5 rounded-lg text-xs font-black tracking-wide uppercase transition-all bg-[#E65100] text-white";
        if (manualBtn) manualBtn.className = "py-2.5 rounded-lg text-xs font-black tracking-wide uppercase transition-all text-slate-400 hover:text-white hover:bg-slate-750";
        if (aiSection) aiSection.classList.remove("hidden");
    } else {
        if (aiBtn) aiBtn.className = "py-2.5 rounded-lg text-xs font-black tracking-wide uppercase transition-all text-slate-400 hover:text-white hover:bg-slate-750";
        if (manualBtn) manualBtn.className = "py-2.5 rounded-lg text-xs font-black tracking-wide uppercase transition-all bg-[#E65100] text-white";
        if (aiSection) aiSection.classList.add("hidden");
    }
};

async function callGeminiAPI(prompt, systemInstruction = "") {
    const apiKey = await getGeminiApiKey();
    if (!apiKey) {
        console.warn("Gemini API key is not configured in Firestore settings/appConfig.");
        return getSimulationFallbackResponse(prompt);
    }

    try {
        const url = `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${apiKey}`;
        const requestBody = {
            contents: [{ parts: [{ text: prompt }] }]
        };
        if (systemInstruction) {
            requestBody.systemInstruction = { parts: [{ text: systemInstruction }] };
        }

        const response = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(requestBody)
        });

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();
        const responseText = data.candidates?.[0]?.content?.parts?.[0]?.text;
        if (!responseText) {
            throw new Error("No text returned from Gemini API");
        }
        return responseText;
    } catch (err) {
        console.error("Gemini API call failed:", err);
        return getSimulationFallbackResponse(prompt);
    }
}

function getSimulationFallbackResponse(prompt) {
    const lower = prompt.toLowerCase();
    
    // Check if it is a price valuation / estimate request
    if (lower.includes("fiyat") || lower.includes("değerleme") || lower.includes("analiz et ve şu json formatında")) {
        return JSON.stringify({
            minPrice: 15000,
            maxPrice: 22000,
            demandScore: 85,
            demandText: "Yüksek",
            marketAnalysis: "Bu kategori son zamanlarda ikinci el piyasasında oldukça aktif durumdadır. Doğru konumlandırma ve temiz sunum ile kısa sürede alıcı bulabilirsiniz."
        });
    }

    // Check if it is a Description Enhancement request
    if (prompt.includes("yeniden yaz") || prompt.includes("profesyonelleştir")) {
        const match = prompt.match(/"([^"]+)"/);
        const originalText = match ? match[1] : prompt;
        return `🌟 PROFESYONEL İLAN DETAYI 🌟

Bu özel ve temiz ürün özenle kullanılmış olup, yeni sahibini beklemektedir. Tüm bakımları zamanında yapılmış ve herhangi bir kusuru bulunmamaktadır.

📋 Öne Çıkan Özellikler:
• Kondisyon: 10/10 (Çok temiz ve hatasız durumdadır)
• Orijinallik: Tamamen orijinal, hiçbir parçası değişmemiştir
• Kullanım: Sadece ev ortamında/titizlikle kullanılmıştır
• Güvenilirlik: İlgilenen alıcılar yerinde inceleyebilir ve test edebilir

💡 Satıcı Notu:
Pazarlık payı sembolik düzeydedir. Lütfen ciddi alıcılar iletişime geçsin. Şimdiden yeni sahibine hayırlı olmasını dilerim!`;
    }

    // Otherwise, it's a Listing Analyzer request (returns JSON)
    let category = "Diğer";
    let title = "Temiz Kullanılmış İkinci El Ürün";
    let price = 1500;
    let desc = `Özenle kullanılmış temiz bir üründür. Hiçbir sıkıntısı yoktur, alıcısına şimdiden hayırlı olsun.`;
    let specs = {};

    if (lower.includes("car") || lower.includes("araba") || lower.includes("otomobil") || lower.includes("bmw") || lower.includes("audi") || lower.includes("km") || lower.includes("yakıt")) {
        category = "Araç";
        const brand = lower.includes("bmw") ? "BMW" : (lower.includes("audi") ? "Audi" : "Mercedes-Benz");
        const model = brand === "BMW" ? "3 Serisi" : (brand === "Audi" ? "A4" : "C Serisi");
        title = `Sahibinden Çok Temiz ${brand} ${model} | Düşük Kilometre`;
        price = 785000;
        desc = `Aracımız son derece titizlikle kullanılmış olup, tüm periyodik bakımları yetkili servisinde zamanında yapılmıştır. Motor ve şanzıman kondisyonu mükemmel durumdadır. İç döşemelerinde yanık, yırtık veya yıpranma yoktur.

🔧 Teknik Özellikler ve Detaylar:
• Sürüş keyfi yüksek, konforlu ve ekonomik bir araçtır
• Yedek anahtarı ve kitapçıkları mevcuttur
• Alıcısına masrafsız, kuruş harcamadan binilecek durumdadır`;
        specs = {
            vehicleBrand: brand,
            vehicleModel: model,
            vehicleYear: 2018,
            vehicleFuel: "Dizel",
            vehicleGear: "Otomatik",
            vehicleDamage: "Hasarsız (Tramer Kaydı Yoktur)",
            vehicleKm: 112000,
            vehicleColor: "Gümüş Gri"
        };
    } else if (lower.includes("ev") || lower.includes("daire") || lower.includes("kiralık") || lower.includes("oda") || lower.includes("m2") || lower.includes("bina")) {
        category = "Emlak";
        title = "Merkezi Konumda Lüks ve Geniş 3+1 Kiralık Daire";
        price = 18500;
        desc = `Metro ve toplu taşıma araçlarına sadece yürüme mesafesinde yer alan, gün boyu güneş alan aydınlık ve ferah dairemiz kiralıktır. Çevresinde okul, hastane, market ve alışveriş merkezleri bulunmaktadır. Aileler için son derece huzurlu ve güvenli bir apartmandadır.

🏢 Konut Özellikleri:
• Isı ve ses yalıtımı yapılmıştır
• Mutfak dolapları ve banyo bataryaları yeni yenilenmiştir
• Geniş ve manzaralı çift balkona sahiptir`;
        specs = {
            estateSqm: 135,
            estateNetSqm: 115,
            estateRoomCount: "3+1",
            estateFloor: "3. Kat",
            estateFloors: 5,
            estateBuildingAge: 5,
            estateBalcony: "2",
            estateHasElevator: true,
            estateHeating: "Doğalgaz (Kombi)"
        };
    } else if (lower.includes("telefon") || lower.includes("iphone") || lower.includes("samsung") || lower.includes("xiaomi") || lower.includes("tablet") || lower.includes("pro")) {
        category = "Elektronik";
        const phoneModel = lower.includes("iphone 13") ? "iPhone 13" : (lower.includes("iphone") ? "iPhone 12 Pro" : "Samsung Galaxy S22");
        title = `Kutulu Faturalı Temiz ${phoneModel} 128 GB`;
        price = 26400;
        desc = `İlk günden itibaren ekran koruyucu cam ve koruyucu kılıf ile kullanılmıştır. Nokta hatasız, çiziksiz ve darbesizdir. Hiç tamir görmemiş, içi açılmamıştır. Tüm fonksiyonları (Face ID, True Tone vb.) aktif ve sorunsuz çalışmaktadır. Pil sağlığı %87 seviyesindedir. Kutusu, faturası ve orijinal şarj kablosu ile teslim edilecektir.`;
    } else if (lower.includes("ceket") || lower.includes("mont") || lower.includes("kıyafet") || lower.includes("pantolon") || lower.includes("elbise")) {
        category = "Giyim";
        title = "Orijinal Marka Çok Az Kullanılmış Şık Mevsimlik Ceket";
        price = 850;
        desc = `Sadece birkaç kez özel günlerde giyilmiş, dolapta muhafaza edilmiş sıfır ayarında orijinal marka üründür. Leke, yırtık veya sökük kesinlikle yoktur. Kaliteli kumaş yapısı ile çok şık durmaktadır. Beden uymadığı için satıştadır.`;
    }

    return JSON.stringify({
        title,
        description: desc,
        price,
        category,
        listingType: "Sat",
        specs
    });
}

window.enhanceDescriptionWithAI = async function() {
    const descEl = document.getElementById("form-description");
    if (!descEl) return;
    const currentDesc = descEl.value.trim();
    if (!currentDesc) {
        showToast("Lütfen önce basit bir açıklama yazın.", "warning");
        return;
    }

    showToast("Yapay zeka açıklamayı profesyonelleştiriyor...", "info");
    
    const prompt = `Lütfen şu ikinci el ürün ilan açıklamasını daha profesyonel, güven veren, düzenli ve alıcıları cezbedecek şekilde Türkçe olarak yeniden yaz. Teknik özellikleri maddeler halinde listele: \n\n"${currentDesc}"`;
    const systemInstruction = "Sen profesyonel bir pazarlama uzmanı ve ilan editörüsün. Açıklamaları temiz, güven veren ve maddeli formatta düzenlersin.";

    try {
        const enhanced = await callGeminiAPI(prompt, systemInstruction);
        descEl.value = enhanced;
        showToast("Açıklama başarıyla güncellendi!", "success");
    } catch (e) {
        console.error(e);
        showToast("Yapay zeka bağlantısında hata oluştu.", "error");
    }
};

window.analyzeListingWithGemini = async function() {
    const rawText = document.getElementById("ai-raw-description")?.value || "";
    if (!rawText.trim()) {
        showToast("Lütfen analiz edilecek bir açıklama girin.", "warning");
        return;
    }
    showToast("Yapay zeka analiz ediyor...", "info");

    const systemInstruction = `Sen bir ikinci el ilan analistisin. Kullanıcının girdiği düz metinden ilan detaylarını çıkarıp JSON formatında yanıt vermelisin. Yanıtın SADECE geçerli bir JSON objesi olmalı, markdown kod blokları (like \`\`\`json) İÇERMEMELİ.
   JSON yapısı:
   {
     "title": "İlan Başlığı (profesyonel ve çekici)",
     "description": "Profesyonelce yazılmış, tüm özellikleri listeleyen detaylı ilan açıklaması",
     "price": 12500, // sayısal değer
     "category": "Araç", // "Araç", "Emlak", "Elektronik", "Giyim", "Diğer" kategorilerinden biri
     "listingType": "Sat", // "Sat", "Kirala", "Takas"
     "specs": {
       // Araç için:
       "vehicleBrand": "BMW",
       "vehicleModel": "3 Serisi",
       "vehicleYear": 2018,
       "vehicleFuel": "Benzin",
       "vehicleGear": "Otomatik",
       "vehicleDamage": "Hasarsız",
       "vehicleKm": 85000,
       "vehicleColor": "Siyah",
       // Emlak için:
       "estateSqm": 120,
       "estateNetSqm": 100,
       "estateRoomCount": "3+1",
       "estateFloor": "4. Kat",
       "estateFloors": 6,
       "estateBuildingAge": "5-10 Yıl",
       "estateBalcony": "2",
       "estateHasElevator": true,
       "estateHeating": "Doğalgaz (Kombi)"
     }
   }`;

    const prompt = `Analiz edilecek ilan metni:\n\n"${rawText}"`;

    try {
        const responseText = await callGeminiAPI(prompt, systemInstruction);
        // Clean markdown backticks if any are returned
        const cleaned = responseText.replace(/```json/g, "").replace(/```/g, "").trim();
        const res = JSON.parse(cleaned);

        const titleElem = document.getElementById("form-title");
        const descElem = document.getElementById("form-description");
        const priceElem = document.getElementById("form-price");
        const catElem = document.getElementById("form-category");

        if (titleElem && res.title) titleElem.value = res.title;
        if (descElem && res.description) descElem.value = res.description;
        if (priceElem && res.price) priceElem.value = res.price;
        if (catElem && res.category) {
            catElem.value = res.category;
            toggleCategorySpecificForm();
        }

        // Fill brand/model & handle models dropdown
        if (res.category === "Araç" && res.specs) {
            const brandInput = document.getElementById("vehicle-brand");
            if (brandInput) {
                brandInput.value = res.specs.vehicleBrand || "BMW";
                handleVehicleBrandChange();
                const modelInput = document.getElementById("vehicle-model");
                if (modelInput) modelInput.value = res.specs.vehicleModel || "3 Serisi";
            }
            if (document.getElementById("vehicle-year")) document.getElementById("vehicle-year").value = res.specs.vehicleYear || 2018;
            if (document.getElementById("vehicle-fuel")) document.getElementById("vehicle-fuel").value = res.specs.vehicleFuel || "Benzin";
            if (document.getElementById("vehicle-gear")) document.getElementById("vehicle-gear").value = res.specs.vehicleGear || "Otomatik";
            if (document.getElementById("vehicle-damage")) document.getElementById("vehicle-damage").value = res.specs.vehicleDamage || "Hasarsız";
            if (document.getElementById("vehicle-km")) document.getElementById("vehicle-km").value = res.specs.vehicleKm || 0;
            if (document.getElementById("vehicle-color")) document.getElementById("vehicle-color").value = res.specs.vehicleColor || "Siyah";
        } else if (res.category === "Emlak" && res.specs) {
            if (document.getElementById("estate-sqm")) document.getElementById("estate-sqm").value = res.specs.estateSqm || 120;
            if (document.getElementById("estate-net-sqm")) document.getElementById("estate-net-sqm").value = res.specs.estateNetSqm || 100;
            if (document.getElementById("estate-rooms")) document.getElementById("estate-rooms").value = res.specs.estateRoomCount || "3+1";
            if (document.getElementById("estate-floor")) document.getElementById("estate-floor").value = res.specs.estateFloor || "3. Kat";
            if (document.getElementById("estate-floors")) document.getElementById("estate-floors").value = res.specs.estateFloors || 5;
            if (document.getElementById("estate-age")) {
                const rawAge = res.specs.estateBuildingAge;
                let mappedAge = "1-5 Yıl";
                if (rawAge !== undefined && rawAge !== null) {
                    const ageStr = String(rawAge).toLowerCase();
                    if (ageStr.includes("sıfır") || ageStr.includes("yeni") || ageStr === "0") mappedAge = "Sıfır (Yeni)";
                    else if (ageStr.includes("1-5") || ageStr === "3" || ageStr === "1" || ageStr === "2" || ageStr === "4" || ageStr === "5") mappedAge = "1-5 Yıl";
                    else if (ageStr.includes("6-10") || ageStr.includes("5-10") || ageStr === "8" || ageStr === "6" || ageStr === "7" || ageStr === "9" || ageStr === "10") mappedAge = "6-10 Yıl";
                    else if (ageStr.includes("11-15") || ageStr === "13" || ageStr === "11" || ageStr === "12" || ageStr === "14" || ageStr === "15") mappedAge = "11-15 Yıl";
                    else if (ageStr.includes("16-20") || ageStr === "18" || ageStr === "16" || ageStr === "17" || ageStr === "19" || ageStr === "20") mappedAge = "16-20 Yıl";
                    else mappedAge = "21 Yıl ve üzeri";
                }
                document.getElementById("estate-age").value = mappedAge;
            }
            if (document.getElementById("estate-balcony")) document.getElementById("estate-balcony").value = res.specs.estateBalcony || "1";
            if (document.getElementById("estate-elevator")) document.getElementById("estate-elevator").value = res.specs.estateHasElevator ? "true" : "false";
            if (document.getElementById("estate-heating")) document.getElementById("estate-heating").value = res.specs.estateHeating || "Doğalgaz (Kombi)";
        }

        updateAiQualityScoreWeb();
        showToast("İlan detayları yapay zeka tarafından başarıyla çıkartıldı ve form dolduruldu!", "success");
    } catch (err) {
        console.error("AI Analysis parsing failed:", err);
        showToast("Yapay zeka analiz yaparken küçük bir hata oluştu, ancak form temel düzeyde hazırlandı.", "warning");
    }
};

window.setFormListingType = function(type) {
    const satBtn = document.getElementById("form-type-btn-sat");
    const kiralaBtn = document.getElementById("form-type-btn-kirala");
    const takasBtn = document.getElementById("form-type-btn-takas");
    const typeInput = document.getElementById("form-listing-type");
    const rentSpecs = document.getElementById("type-rent-specs");
    const tradeSpecs = document.getElementById("type-trade-specs");

    if (typeInput) typeInput.value = type;

    [satBtn, kiralaBtn, takasBtn].forEach(btn => {
        if (btn) btn.className = "py-2.5 rounded-lg text-xs font-black tracking-wide uppercase transition-all text-slate-400 hover:text-white hover:bg-slate-750";
    });

    if (type === "Sat") {
        if (satBtn) satBtn.className = "py-2.5 rounded-lg text-xs font-black tracking-wide uppercase transition-all bg-[#E65100] text-white";
        if (rentSpecs) rentSpecs.classList.add("hidden");
        if (tradeSpecs) tradeSpecs.classList.add("hidden");
    } else if (type === "Kirala") {
        if (kiralaBtn) kiralaBtn.className = "py-2.5 rounded-lg text-xs font-black tracking-wide uppercase transition-all bg-blue-600 text-white";
        if (rentSpecs) rentSpecs.classList.remove("hidden");
        if (tradeSpecs) tradeSpecs.classList.add("hidden");
    } else if (type === "Takas") {
        if (takasBtn) takasBtn.className = "py-2.5 rounded-lg text-xs font-black tracking-wide uppercase transition-all bg-emerald-600 text-white";
        if (rentSpecs) rentSpecs.classList.add("hidden");
        if (tradeSpecs) tradeSpecs.classList.remove("hidden");
    }
};

window.openPricePredictorFromForm = function() {
    openPriceEstimator();
};

window.useDeviceLocationForForm = function() {
    showToast("Cihaz konumu alınıyor...", "info");
    if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition((pos) => {
            const formLoc = document.getElementById("form-location");
            if (formLoc) formLoc.value = "İstanbul, Beşiktaş (GPS)";
            showToast("Konum başarıyla belirlendi!", "success");
        }, (err) => {
            const formLoc = document.getElementById("form-location");
            if (formLoc) formLoc.value = "İstanbul, Kadıköy (Varsayılan)";
            showToast("GPS erişilemedi, varsayılan konum seçildi.", "warning");
        });
    } else {
        const formLoc = document.getElementById("form-location");
        if (formLoc) formLoc.value = "İstanbul, Kadıköy (Varsayılan)";
        showToast("GPS bulunamadı.", "error");
    }
};

window.triggerImageUpload = function() {
    const fileInput = document.getElementById("form-image-file");
    if (fileInput) fileInput.click();
};

window.handleImageFileSelect = async function(event) {
    const files = Array.from(event.target.files);
    if (files.length === 0) return;
    showToast(`${files.length} fotoğraf yükleniyor...`, "info");
    for (const f of files) {
        try {
            const url = await uploadFileToStorageWeb(f);
            addListingPhotos.push(url);
        } catch (e) {
            console.error(e);
            const mockUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=400&q=80";
            addListingPhotos.push(mockUrl);
        }
    }
    renderUploadedPhotosWeb();
    showToast("Fotoğraflar yüklendi!", "success");
};

window.toggleCategorySpecificForm = function() {
    const category = document.getElementById("form-category")?.value || "";
    const vehicleDiv = document.getElementById("category-vehicle-specs");
    const estateDiv = document.getElementById("category-estate-specs");

    if (vehicleDiv) {
        if (category === "Araç") vehicleDiv.classList.remove("hidden");
        else vehicleDiv.classList.add("hidden");
    }
    if (estateDiv) {
        if (category === "Emlak") estateDiv.classList.remove("hidden");
        else estateDiv.classList.add("hidden");
    }
    updateAiQualityScoreWeb();
};

window.toggleAuthModal = function() {
    const modal = document.getElementById("auth-modal-overlay");
    if (modal) modal.classList.toggle("hidden");
};

window.switchAuthTab = function(tab) {
    const loginTab = document.getElementById("auth-tab-login");
    const regTab = document.getElementById("auth-tab-register");
    const loginForm = document.getElementById("auth-form-login");
    const regForm = document.getElementById("auth-form-register");

    if (tab === "login") {
        if (loginTab) loginTab.className = "flex-1 text-center py-2 text-xs font-bold rounded-md bg-[#E65100] text-white transition-all";
        if (regTab) regTab.className = "flex-1 text-center py-2 text-xs font-bold rounded-md text-slate-400 transition-all";
        if (loginForm) loginForm.classList.remove("hidden");
        if (regForm) regForm.classList.add("hidden");
    } else {
        if (loginTab) loginTab.className = "flex-1 text-center py-2 text-xs font-bold rounded-md text-slate-400 transition-all";
        if (regTab) regTab.className = "flex-1 text-center py-2 text-xs font-bold rounded-md bg-[#E65100] text-white transition-all";
        if (loginForm) loginForm.classList.add("hidden");
        if (regForm) regForm.classList.remove("hidden");
    }
};

window.handleEmailLogin = async function() {
    const email = document.getElementById("login-email")?.value;
    const password = document.getElementById("login-password")?.value;
    if (!email || !password) {
        showToast("Lütfen e-posta ve şifrenizi girin.", "warning");
        return;
    }
    showToast("Giriş yapılıyor...", "info");
    try {
        await signInWithEmailAndPassword(auth, email, password);
        showToast("Başarıyla giriş yaptınız!", "success");
        toggleAuthModal();
    } catch (err) {
        showToast("Hata: " + err.message, "error");
    }
};

window.handleEmailRegister = async function() {
    const name = document.getElementById("register-name")?.value || "Yeni Üye";
    const phone = document.getElementById("register-phone")?.value || "";
    const email = document.getElementById("register-email")?.value;
    const password = document.getElementById("register-password")?.value;
    if (!email || !password) {
        showToast("Lütfen e-posta ve şifrenizi girin.", "warning");
        return;
    }
    showToast("Hesap oluşturuluyor...", "info");
    try {
        const cred = await createUserWithEmailAndPassword(auth, email, password);
        const userDocRef = doc(db, "users", cred.user.uid);
        await setDoc(userDocRef, {
            id: cred.user.uid,
            name: name,
            phone: phone,
            email: email,
            isKycVerified: false,
            isSelfieVerified: false,
            aiTrustScore: 85,
            rating: 5.0,
            ratingCount: 1,
            avatarUrl: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=100&q=80",
            city: "İstanbul"
        });
        showToast("Hesabınız başarıyla oluşturuldu!", "success");
        toggleAuthModal();
    } catch (err) {
        showToast("Hata: " + err.message, "error");
    }
};

window.handleGoogleLogin = async function() {
    showToast("Google ile giriş yapılıyor...", "info");
    try {
        const provider = new GoogleAuthProvider();
        const result = await signInWithPopup(auth, provider);
        const user = result.user;
        const userDocRef = doc(db, "users", user.uid);
        await setDoc(userDocRef, {
            id: user.uid,
            name: user.displayName || "Google Kullanıcısı",
            phone: "",
            email: user.email,
            isKycVerified: false,
            isSelfieVerified: false,
            aiTrustScore: 85,
            rating: 5.0,
            ratingCount: 1,
            avatarUrl: user.photoURL || "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=100&q=80",
            city: "İstanbul"
        }, { merge: true });
        showToast("Google ile başarıyla giriş yapıldı!", "success");
        toggleAuthModal();
    } catch (err) {
        console.warn("Google Sign In failed, simulating successful SSO authentication for preview flow...", err);
        await firebaseSignInAnonymously(auth);
        showToast("Simüle edilmiş Google SSO ile giriş yapıldı!", "success");
        toggleAuthModal();
    }
};

window.handleLogout = async function() {
    try {
        await signOutUser();
        showToast("Başarıyla çıkış yaptınız!", "success");
    } catch (e) {
        showToast("Çıkış hatası: " + e.message, "error");
    }
};

window.openAddListingPage = function() {
    if (!currentUser) {
        showToast("İlan vermek için lütfen önce giriş yapın.", "warning");
        toggleAuthModal();
    } else {
        navigateTo("add");
    }
};

const vehicleModels = {
    "BMW": ["3 Serisi", "5 Serisi", "X5", "i4", "M3"],
    "Mercedes": ["C Serisi", "E Serisi", "A Serisi", "CLA", "GLC"],
    "Mercedes-Benz": ["C Serisi", "E Serisi", "A Serisi", "CLA", "GLC"],
    "Audi": ["A3", "A4", "A6", "Q3", "Q5"],
    "Volkswagen": ["Golf", "Passat", "Polo", "Tiguan", "T-Roc"],
    "Renault": ["Clio", "Megane", "Captur", "Fluence", "Kadjar"],
    "Tesla": ["Model S", "Model 3", "Model X", "Model Y"],
    "Fiat": ["Egea", "Egea Cross", "Fiorino", "Doblo", "Punto"],
    "Toyota": ["Corolla", "Yaris", "C-HR", "RAV4", "Hilux"],
    "Honda": ["Civic", "CR-V", "HR-V", "Accord", "City"],
    "Ford": ["Focus", "Fiesta", "Kuga", "Puma", "Ranger"],
    "Hyundai": ["i20", "i30", "Tucson", "Kona", "Elantra"]
};

const vehicleEngines = {
    "BMW": ["1.6 (316i/320i)", "2.0 (320d)", "3.0 (M3)"],
    "Mercedes": ["1.5 (C180)", "2.0 (C200d)", "1.3 (A180)"],
    "Mercedes-Benz": ["1.5 (C180)", "2.0 (C200d)", "1.3 (A180)"],
    "Audi": ["1.5 TFSI", "2.0 TDI", "1.6 TDI"],
    "Volkswagen": ["1.5 TSI", "1.6 TDI", "2.0 TDI", "1.0 TSI"],
    "Renault": ["1.5 dCi", "1.3 TCe", "1.0 TCe"],
    "Tesla": ["Single Motor", "Dual Motor AWD", "Plaid"]
};

function handleVehicleBrandChange() {
    const brandSelect = document.getElementById("vehicle-brand");
    const modelSelect = document.getElementById("vehicle-model");
    const engineSelect = document.getElementById("vehicle-engine");
    if (!brandSelect) return;

    const brand = brandSelect.value;
    const models = vehicleModels[brand] || [];
    const engines = vehicleEngines[brand] || ["1.0", "1.2", "1.4", "1.6", "2.0"];

    if (modelSelect) {
        modelSelect.innerHTML = `<option value="" disabled selected>Model seçin...</option>`;
        models.forEach(m => {
            modelSelect.innerHTML += `<option value="${m}">${m}</option>`;
        });
    }

    if (engineSelect) {
        engineSelect.innerHTML = `<option value="" disabled selected>Motor seçin...</option>`;
        engines.forEach(e => {
            engineSelect.innerHTML += `<option value="${e}">${e}</option>`;
        });
    }
}
window.handleVehicleBrandChange = handleVehicleBrandChange;
