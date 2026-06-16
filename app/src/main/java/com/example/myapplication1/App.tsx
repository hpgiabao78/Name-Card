import React, { useState, useEffect, useMemo, useRef } from 'react';
import { motion, AnimatePresence } from 'motion/react';
import { QRCodeSVG } from 'qrcode.react'; // Standard import
import {
  CreditCard,
  Share2,
  Users,
  BarChart3,
  Settings,
  Edit,
  Trash2,
  Plus,
  Download,
  QrCode,
  Search,
  UserPlus,
  Save,
  Mail,
  Phone,
  MapPin,
  Calendar,
  IdCard,
  Briefcase,
  Building2,
  User,
  LogOut,
  CheckCircle2,
  AlertCircle,
  FileText,
  Code,
  Copy,
  Sparkles,
  Smartphone,
  ChevronRight,
  RefreshCw,
  FileDown,
  Info,
  BadgeCheck,
  Check,
  SmartphoneNfc,
  ExternalLink,
  ChevronDown
} from 'lucide-react';
import {
  UserProfile,
  CustomContactLink,
  SmartContact,
  InteractionMetric
} from './types';
import {
  androidReviewReport,
  gradleCode,
  manifestProviderCode,
  filePathsXml,
  mainActivityCode,
  kotlinUtilsCode
} from './data/kotlinCode';

export default function App() {
  // 1. SESSION STATE SIMULATION
  const [profile, setProfile] = useState<UserProfile>(() => {
    const saved = localStorage.getItem('android_sim_profile');
    if (saved) {
      try { return JSON.parse(saved); } catch (e) { /* fallback */ }
    }
    return {
      id: "usr_998811",
      name: "Nguyên Hoàng Việt",
      email: "hoangviet.digital@gmail.com",
      photoUrl: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=300",
      provider: "Google Login",
      cccd: "034096009812",
      dob: "24/08/1996",
      address: "128 Đường Láng, Đống Đa, Hà Nội",
      phoneNumber: "0968889999",
      jobTitle: "Trưởng Phòng Phát Triển Giải Pháp",
      company: "VNPT Group",
      bio: "Chuyên viên giải pháp công nghệ số với hơn 8 năm kiến thiết cơ sở hạ tầng thông tin, giải pháp thanh toán Tap-to-Share và NFC thông minh toàn diện.",
      customLinks: [
        { id: "1", platform: "Zalo", value: "zalo.me/0968889999" },
        { id: "2", platform: "Facebook", value: "facebook.com/viet.nguyenhoang" },
        { id: "3", platform: "LinkedIn", value: "linkedin.com/in/vietnguyen96" },
        { id: "4", platform: "Website", value: "vietdev.vn" }
      ]
    };
  });

  useEffect(() => {
    localStorage.setItem('android_sim_profile', JSON.stringify(profile));
  }, [profile]);

  // 2. EMULATOR UI NAVIGATION STATE
  const [activeTab, setActiveTab] = useState<'card' | 'share' | 'contacts' | 'analytics' | 'settings'>('card');
  const [isEditMode, setIsEditMode] = useState(false);
  const [copiedText, setCopiedText] = useState<string | null>(null);
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  // Form states during simulation editing
  const [editFields, setEditFields] = useState<UserProfile>({ ...profile });
  const [errors, setErrors] = useState<Record<string, string>>({});

  // Dynamic dropdown choice in lists
  const [selectedPlatformToAdd, setSelectedPlatformToAdd] = useState<'Zalo' | 'Facebook' | 'LinkedIn' | 'Phone' | 'Email' | 'Website'>('Zalo');

  // Contacts Screen Simulation
  const [contacts, setContacts] = useState<SmartContact[]>(() => {
    return [
      { id: 1, name: "Trần Thế Khoa", email: "khoa.tran@greensoft.com", phone: "0905112233" },
      { id: 2, name: "Lê Thị Hồng Nhung", email: "nhung.le@vinamilk.com.vn", phone: "0914888777" },
      { id: 3, name: "Phạm Việt Bách", email: "bach.creative@agency.vn", phone: "0972345678" }
    ];
  });
  const [searchQuery, setSearchQuery] = useState("");
  const [newContactName, setNewContactName] = useState("");
  const [newContactEmail, setNewContactEmail] = useState("");
  const [newContactPhone, setNewContactPhone] = useState("");
  const [showAddContactDialog, setShowAddContactDialog] = useState(false);

  // Share Dialog in Card screen simulator
  const [showActionSheet, setShowActionSheet] = useState(false);
  const [showQRModal, setShowQRModal] = useState(false);

  // Code Tab on the developer panel
  const [activeCodeTab, setActiveCodeTab] = useState<'review' | 'activity' | 'utils' | 'build'>('review');

  // Sync edit fields when entering edit mode
  useEffect(() => {
    if (isEditMode) {
      setEditFields({ ...profile });
      setErrors({});
    }
  }, [isEditMode, profile]);

  const showToast = (msg: string) => {
    setToastMessage(msg);
    setTimeout(() => {
      setToastMessage(null);
    }, 3000);
  };

  // Toast control
  const triggerCopy = (text: string, label: string) => {
    navigator.clipboard.writeText(text);
    setCopiedText(label);
    showToast(`Đã sao chép mã nguồn ${label}!`);
    setTimeout(() => setCopiedText(null), 2000);
  };

  // Validation & Save Handler
  const handleSaveProfile = () => {
    const errs: Record<string, string> = {};
    if (!editFields.name.trim()) {
      errs.name = "Họ và tên không được phép để trống";
    }
    if (editFields.email && !/^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,4}$/i.test(editFields.email)) {
      errs.email = "Định dạng Email không chính xác";
    }

    if (Object.keys(errs).length > 0) {
      setErrors(errs);
      showToast("Vui lòng sửa các lỗi dữ liệu đầu vào!");
      return;
    }

    setProfile({ ...editFields });
    setIsEditMode(false);
    showToast("Đã lưu thông tin danh thiếp thành công!");
  };

  // Dynamic social media list operations
  const handleAddCustomLink = () => {
    const newLink: CustomContactLink = {
      id: Date.now().toString(),
      platform: selectedPlatformToAdd,
      value: ""
    };
    setEditFields(prev => ({
      ...prev,
      customLinks: [...prev.customLinks, newLink]
    }));
  };

  const handleRemoveCustomLink = (id: string) => {
    setEditFields(prev => ({
      ...prev,
      customLinks: prev.customLinks.filter(lnk => lnk.id !== id)
    }));
  };

  const handleUpdateLinkValue = (id: string, value: string) => {
    setEditFields(prev => ({
      ...prev,
      customLinks: prev.customLinks.map(lnk => lnk.id === id ? { ...lnk, value } : lnk)
    }));
  };

  const handleUpdateLinkPlatform = (id: string, platform: any) => {
    setEditFields(prev => ({
      ...prev,
      customLinks: prev.customLinks.map(lnk => lnk.id === id ? { ...lnk, platform } : lnk)
    }));
  };

  // Real Web-VCF Exporter
  const handleDownloadVCF = () => {
    let vcard = `BEGIN:VCARD
VERSION:3.0
N:;${profile.name};;;
FN:${profile.name}
`;
    if (profile.jobTitle) vcard += `TITLE:${profile.jobTitle}\n`;
    if (profile.company) vcard += `ORG:${profile.company}\n`;
    if (profile.phoneNumber) vcard += `TEL;TYPE=CELL,VOICE:${profile.phoneNumber}\n`;
    if (profile.email) vcard += `EMAIL;TYPE=PREF,INTERNET:${profile.email}\n`;
    if (profile.address) vcard += `ADR;TYPE=WORK:;;${profile.address};;;;\n`;
    if (profile.bio) vcard += `NOTE:${profile.bio.replace(/\n/g, '\\n')}\n`;

    profile.customLinks.forEach(link => {
      vcard += `URL;TYPE=${link.platform.toUpperCase()}:${link.value}\n`;
    });
    vcard += "END:VCARD";

    const blob = new Blob([vcard], { type: 'text/vcard;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", `${profile.name.replace(/\s+/g, '_')}_danh_thiep.vcf`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    showToast("Đã thiết lập và tải file vCard (VCF) về thiết bị!");
  };

  // Real Image QR Exporter
  const handleDownloadQRImage = () => {
    const svgElement = document.getElementById("qr-svg-sim");
    if (svgElement) {
      const svgString = new XMLSerializer().serializeToString(svgElement);
      const svgBlob = new Blob([svgString], { type: 'image/svg+xml;charset=utf-8' });
      const blobURL = URL.createObjectURL(svgBlob);
      const image = new Image();

      image.onload = () => {
        const canvas = document.createElement('canvas');
        canvas.width = 400;
        canvas.height = 400;
        const context = canvas.getContext('2d');
        if (context) {
          // background
          context.fillStyle = '#FFFFFF';
          context.fillRect(0, 0, 400, 400);
          context.drawImage(image, 50, 50, 300, 300);

          const pngUrl = canvas.toDataURL("image/png");
          const downloadLink = document.createElement("a");
          downloadLink.href = pngUrl;
          downloadLink.download = `QR_TAP_CARD_${profile.name.replace(/\s+/g, '_')}.png`;
          document.body.appendChild(downloadLink);
          downloadLink.click();
          document.body.removeChild(downloadLink);
          showToast("Đã lưu hình ảnh Mã QR vào thư mục tải về!");
        }
      };
      image.src = blobURL;
    }
  };

  // Contact add handler
  const handleAddContact = () => {
    if (!newContactName.trim() || !newContactPhone.trim()) {
      showToast("Vui lòng nhập Tên và Số điện thoại!");
      return;
    }
    const newC: SmartContact = {
      id: Date.now(),
      name: newContactName,
      email: newContactEmail || "chua_nhap@gmail.com",
      phone: newContactPhone
    };
    setContacts(prev => [newC, ...prev]);
    setNewContactName("");
    setNewContactEmail("");
    setNewContactPhone("");
    setShowAddContactDialog(false);
    showToast("Đã thêm liên hệ mới vào danh bạ!");
  };

  // Filter contacts
  const filteredContacts = useMemo(() => {
    if (!searchQuery.trim()) return contacts;
    const q = searchQuery.toLowerCase();
    return contacts.filter(c => c.name.toLowerCase().includes(q) || c.phone.includes(q) || c.email.toLowerCase().includes(q));
  }, [contacts, searchQuery]);

  // Analytics helper data
  const chartData: InteractionMetric[] = [
    { date: 'T2', views: 24, clicks: 12, saves: 3 },
    { date: 'T3', views: 32, clicks: 19, saves: 5 },
    { date: 'T4', views: 48, clicks: 28, saves: 11 },
    { date: 'T5', views: 65, clicks: 42, saves: 18 },
    { date: 'T6', views: 80, clicks: 61, saves: 27 },
    { date: 'T7', views: 124, clicks: 95, saves: 44 },
    { date: 'CN', views: 145, clicks: 112, saves: 52 },
  ];

  return (
    <div className="min-h-screen bg-slate-900 text-slate-100 font-sans selection:bg-emerald-500 selection:text-white antialiased flex flex-col">
      {/* 1. TOP INTERACTIVE CONTROL MODULE HEADER */}
      <header className="border-b border-slate-800 bg-slate-950 px-6 py-4 sticky top-0 z-20 shadow-md">
        <div className="max-w-7xl mx-auto flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="p-2.5 bg-emerald-500/10 rounded-xl border border-emerald-500/20 text-emerald-400">
              <Smartphone className="w-6 h-6 animate-pulse" />
            </div>
            <div>
              <div className="flex items-center gap-1.5">
                <h1 className="text-xl font-bold tracking-tight text-white font-display">Trung tâm Mô phỏng & Lập trình Thẻ Android</h1>
                <span className="px-2 py-0.5 bg-emerald-500/20 text-emerald-400 text-[10px] font-bold uppercase rounded border border-emerald-500/30">Vietnamese Edition</span>
              </div>
              <p className="text-xs text-slate-400 mt-0.5">Hỗ trợ giao diện Android Jetpack Compose · Sửa lỗi Logic · Tải QR & vCard 100% Thực tế</p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <div className="text-right hidden xl:block">
              <span className="text-xs text-slate-500 block">Thời gian hệ thống (UTC)</span>
              <span className="text-xs font-mono font-semibold text-emerald-400">2026-06-13 07:24:29</span>
            </div>
            <button
              onClick={() => {
                // Reset emulator state to default
                localStorage.removeItem('android_sim_profile');
                window.location.reload();
              }}
              className="flex items-center gap-1.5 text-xs bg-slate-800 hover:bg-slate-700 active:bg-slate-600 px-3 py-2 rounded-lg border border-slate-700 hover:border-slate-600 transition"
              title="Đặt lại cấu hình mô phỏng ban đầu"
            >
              <RefreshCw className="w-3.5 h-3.5 text-slate-300" />
              Reset Config
            </button>
          </div>
        </div>
      </header>

      {/* 2. CORE WORKSPACE */}
      <main className="flex-1 max-w-7xl w-full mx-auto p-4 lg:p-6 grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">

        {/* =========================================================
            SECTION B: LEFT COLUMN - 3D ANDROID MOBILE PHONE EMULATOR
            ========================================================= */}
        <section className="lg:col-span-5 flex flex-col items-center justify-center py-2 h-full">
          <div className="text-center mb-3">
            <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider block">Trình giả lập Android OS</span>
            <span className="text-xs text-emerald-400/80 font-mono flex items-center justify-center gap-1 mt-0.5">
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-ping"></span>
              Đang Chạy Live: Thẻ Screen (Material Design 3)
            </span>
          </div>

          {/* PHYSICAL PHONE SHELL */}
          <div className="relative w-full max-w-[365px] h-[720px] bg-slate-950 rounded-[48px] p-3.5 shadow-2xl border-4 border-slate-800 shadow-emerald-900/10 flex flex-col overflow-hidden">

            {/* Dynamic Camera Notch / Dynamic Island */}
            <div className="absolute top-5 left-1/2 transform -translate-x-1/2 w-32 h-6 bg-black rounded-full z-30 flex items-center justify-center">
              <div className="w-2.5 h-2.5 bg-slate-900 rounded-full border border-slate-800 ml-4"></div>
              <div className="w-1.5 h-1.5 bg-indigo-900 rounded-full ml-auto mr-4"></div>
            </div>

            {/* Simulated Android Status Bar */}
            <div className="h-6 flex items-center justify-between px-6 text-[11px] font-mono font-medium text-slate-300 z-20 mt-1 select-none">
              <span>9:24 SA</span>
              <div className="flex items-center gap-1.5">
                <span className="text-[9px] bg-slate-800 px-1 py-0.2 rounded text-slate-400 font-bold border border-slate-700">Viettel 5G</span>
                <span className="text-[10px]">99%</span>
                <div className="w-5 h-2.5 bg-emerald-500 rounded-sm border border-slate-100 flex items-center p-0.5">
                  <div className="w-full h-full bg-slate-950 rounded-[2px]"></div>
                </div>
              </div>
            </div>

            {/* SCREEN BOUNDARY - WHITE RUNNING THE APP */}
            <div className="flex-1 bg-slate-50 rounded-[34px] p-4 flex flex-col justify-between overflow-y-auto text-slate-950 relative">

              {/* INNER VIEW CONTENT */}
              <div className="flex-1 flex flex-col">

                {/* A. CARD SCREEN TAB */}
                {activeTab === 'card' && (
                  <div className="flex-1 flex flex-col gap-4 text-xs">

                    {/* Header */}
                    <div className="flex items-center justify-between">
                      <div>
                        <span className="text-slate-400 text-[10px] uppercase font-bold tracking-wider">Chào ngày mới,</span>
                        <h2 className="text-base font-bold text-slate-900 leading-tight truncate max-w-[180px]">{profile.name}</h2>
                      </div>
                      <button
                        onClick={() => setIsEditMode(!isEditMode)}
                        className={`p-1.5 rounded-full transition flex items-center justify-center ${
                          isEditMode
                            ? 'bg-rose-100 text-rose-600 hover:bg-rose-200'
                            : 'bg-emerald-100 text-emerald-700 hover:bg-emerald-200'
                        }`}
                        title={isEditMode ? "Hủy chỉnh sửa" : "Tùy chỉnh thông tin"}
                      >
                        {isEditMode ? <Trash2 className="w-4 h-4" /> : <Edit className="w-4 h-4" />}
                      </button>
                    </div>

                    {isEditMode ? (
                      /* CARD EDIT MODE ACTIVE IN EMULATOR */
                      <div className="flex-1 flex flex-col gap-3">
                        <div className="p-2.5 bg-emerald-50 text-emerald-800 rounded-xl border border-emerald-200 flex items-start gap-2.5">
                          <Info className="w-4 h-4 text-emerald-600 mt-0.5 flex-shrink-0" />
                          <p className="text-[10px] leading-relaxed">
                            <strong>Chế độ tùy chỉnh</strong>: Cập nhật thông tin thời gian thực. Bấm lưu để đồng bộ hóa local storage giả lập.
                          </p>
                        </div>

                        {/* Edit fields scroll container */}
                        <div className="flex-1 max-h-[380px] overflow-y-auto space-y-3 pr-1">

                          <div>
                            <label className="block text-[10px] font-bold text-slate-500 mb-1 uppercase">Họ và tên *</label>
                            <input
                              type="text"
                              value={editFields.name}
                              onChange={e => setEditFields({ ...editFields, name: e.target.value })}
                              className={`w-full p-2 border rounded-lg text-xs focus:ring-2 focus:ring-emerald-500 outline-none text-slate-900 bg-white ${errors.name ? 'border-rose-500 bg-rose-50' : 'border-slate-200'}`}
                              placeholder="Họ và tên bắt buộc"
                            />
                            {errors.name && <span className="text-rose-500 text-[9px] mt-0.5 block">{errors.name}</span>}
                          </div>

                          <div className="grid grid-cols-2 gap-2">
                            <div>
                              <label className="block text-[10px] font-bold text-slate-500 mb-1 uppercase">Chức vụ</label>
                              <input
                                type="text"
                                value={editFields.jobTitle}
                                onChange={e => setEditFields({ ...editFields, jobTitle: e.target.value })}
                                className="w-full p-2 border border-slate-200 rounded-lg text-xs outline-none focus:ring-2 focus:ring-emerald-500 text-slate-900 bg-white"
                                placeholder="Ví dụ: Giám đốc kĩ thuật"
                              />
                            </div>
                            <div>
                              <label className="block text-[10px] font-bold text-slate-500 mb-1 uppercase">Tên Công ty</label>
                              <input
                                type="text"
                                value={editFields.company}
                                onChange={e => setEditFields({ ...editFields, company: e.target.value })}
                                className="w-full p-2 border border-slate-200 rounded-lg text-xs outline-none focus:ring-2 focus:ring-emerald-500 text-slate-900 bg-white"
                                placeholder="VNPT, Viettel..."
                              />
                            </div>
                          </div>

                          <div>
                            <label className="block text-[10px] font-bold text-slate-500 mb-1 uppercase">Bio / Lời giới thiệu</label>
                            <textarea
                              rows={2}
                              value={editFields.bio}
                              onChange={e => setEditFields({ ...editFields, bio: e.target.value })}
                              className="w-full p-2 border border-slate-200 rounded-lg text-xs outline-none focus:ring-2 focus:ring-emerald-500 text-slate-900 bg-white"
                              placeholder="Ghi dòng giới thiệu ngắn gọn..."
                            />
                          </div>

                          <div className="grid grid-cols-2 gap-2">
                            <div>
                              <label className="block text-[10px] font-bold text-slate-500 mb-1 uppercase">Số Điện thoại</label>
                              <input
                                type="tel"
                                value={editFields.phoneNumber}
                                onChange={e => setEditFields({ ...editFields, phoneNumber: e.target.value })}
                                className="w-full p-2 border border-slate-200 rounded-lg text-xs outline-none focus:ring-2 focus:ring-emerald-500 text-slate-900 bg-white"
                                placeholder="Điện thoại..."
                              />
                            </div>
                            <div>
                              <label className="block text-[10px] font-bold text-slate-500 mb-1 uppercase">Email cá nhân</label>
                              <input
                                type="email"
                                value={editFields.email}
                                onChange={e => {
                                  setEditFields({ ...editFields, email: e.target.value });
                                  if (errors.email) setErrors({ ...errors, email: "" });
                                }}
                                className={`w-full p-2 border rounded-lg text-xs focus:ring-2 focus:ring-emerald-500 outline-none text-slate-900 bg-white ${errors.email ? 'border-rose-500 bg-rose-50' : 'border-slate-200'}`}
                                placeholder="Email..."
                              />
                              {errors.email && <span className="text-rose-500 text-[9px] mt-0.5 block">{errors.email}</span>}
                            </div>
                          </div>

                          <div className="grid grid-cols-2 gap-2">
                            <div>
                              <label className="block text-[10px] font-bold text-slate-500 mb-1 uppercase">Số CCCD</label>
                              <input
                                type="text"
                                value={editFields.cccd}
                                onChange={e => setEditFields({ ...editFields, cccd: e.target.value })}
                                className="w-full p-2 border border-slate-200 rounded-lg text-xs outline-none focus:ring-2 focus:ring-emerald-500 text-slate-900 bg-white"
                                placeholder="Căn cước công dân"
                              />
                            </div>
                            <div>
                              <label className="block text-[10px] font-bold text-slate-500 mb-1 uppercase">Ngày Sinh</label>
                              <input
                                type="text"
                                value={editFields.dob}
                                onChange={e => setEditFields({ ...editFields, dob: e.target.value })}
                                className="w-full p-2 border border-slate-200 rounded-lg text-xs outline-none focus:ring-2 focus:ring-emerald-500 text-slate-900 bg-white"
                                placeholder="dd/mm/yyyy"
                              />
                            </div>
                          </div>

                          <div>
                            <label className="block text-[10px] font-bold text-slate-500 mb-1 uppercase">Địa chỉ thường trú</label>
                            <input
                              type="text"
                              value={editFields.address || ''}
                              onChange={e => setEditFields({ ...editFields, address: e.target.value })}
                              className="w-full p-2 border border-slate-200 rounded-lg text-xs outline-none focus:ring-2 focus:ring-emerald-500 text-slate-900 bg-white"
                              placeholder="Địa chỉ cư trú..."
                            />
                          </div>

                          {/* Dynamic Contact Fields */}
                          <div className="pt-2 border-t border-slate-200">
                            <div className="flex items-center justify-between mb-2">
                              <span className="text-[10px] font-bold text-slate-700 uppercase">Mạng xã hội động ({editFields.customLinks.length})</span>
                              <div className="flex gap-1">
                                <select
                                  value={selectedPlatformToAdd}
                                  onChange={e => setSelectedPlatformToAdd(e.target.value as any)}
                                  className="text-[10px] p-1 border border-slate-200 rounded bg-white text-slate-800"
                                >
                                  <option value="Zalo">Zalo</option>
                                  <option value="Facebook">Facebook</option>
                                  <option value="LinkedIn">LinkedIn</option>
                                  <option value="Phone">Điện thoại</option>
                                  <option value="Email">Email</option>
                                  <option value="Website">Website</option>
                                </select>
                                <button
                                  onClick={handleAddCustomLink}
                                  className="p-1 bg-emerald-50 text-emerald-700 border border-emerald-200 rounded hover:bg-emerald-100 flex items-center justify-center"
                                  title="Thêm"
                                >
                                  <Plus className="w-3 h-3" />
                                </button>
                              </div>
                            </div>

                            {editFields.customLinks.length === 0 ? (
                              <div className="text-[10px] text-slate-400 italic text-center py-2 bg-slate-50 rounded-lg border border-dashed border-slate-200">
                                Chưa có trường liên hệ xã hội động. Thêm mới ở trên.
                              </div>
                            ) : (
                              <div className="space-y-2">
                                {editFields.customLinks.map((link) => (
                                  <div key={link.id} className="flex items-center gap-1.5 bg-slate-50 p-1.5 rounded-lg border border-slate-200">
                                    <span className="text-[10px] select-none text-slate-500 w-14 font-semibold text-center py-1 bg-slate-200 rounded">
                                      {link.platform}
                                    </span>
                                    <input
                                      type="text"
                                      value={link.value}
                                      onChange={e => handleUpdateLinkValue(link.id, e.target.value)}
                                      placeholder={`Nhập link / SĐT ${link.platform}`}
                                      className="flex-1 text-[11px] p-1 bg-white border border-slate-200 rounded focus:ring-1 focus:ring-emerald-500 outline-none text-slate-800"
                                    />
                                    <button
                                      onClick={() => handleRemoveCustomLink(link.id)}
                                      className="p-1 hover:bg-rose-50 rounded text-rose-500"
                                    >
                                      <Trash2 className="w-3.5 h-3.5" />
                                    </button>
                                  </div>
                                ))}
                              </div>
                            )}
                          </div>
                        </div>

                        {/* Finish edits block */}
                        <div className="grid grid-cols-2 gap-2 pt-2 border-t border-slate-100">
                          <button
                            onClick={() => setIsEditMode(false)}
                            className="w-full py-2 bg-slate-200 hover:bg-slate-300 rounded-lg text-[11px] font-semibold text-slate-700 transition"
                          >
                            Hủy bỏ
                          </button>
                          <button
                            onClick={handleSaveProfile}
                            className="w-full py-2 bg-emerald-600 hover:bg-emerald-700 active:bg-emerald-800 rounded-lg text-[11px] font-semibold text-white transition flex items-center justify-center gap-1"
                          >
                            <Save className="w-3 h-3" />
                            Lưu cấu hình
                          </button>
                        </div>
                      </div>
                    ) : (
                      /* CARD PREVIEW/READ-ONLY MODE (THE DEFAULT) */
                      <div className="flex-1 flex flex-col gap-3">

                        {/* 1. MASTER DIGITAL CARD DRAWING */}
                        <div className="w-full h-[180px] bg-slate-950 rounded-2xl relative shadow-lg overflow-hidden flex flex-col justify-between p-4 text-white">
                          {/* Card pattern */}
                          <div className="absolute inset-0 bg-gradient-to-br from-indigo-950/20 via-slate-900 to-slate-950"></div>
                          <div className="absolute right-0 bottom-0 w-32 h-32 bg-emerald-500/10 rounded-full blur-2xl"></div>

                          <div className="relative z-10 flex items-center justify-between">
                            <span className="text-[8px] tracking-widest text-emerald-400 font-bold uppercase">TAP CARD PRO</span>
                            <SmartphoneNfc className="w-5 h-5 text-emerald-400" />
                          </div>

                          <div className="relative z-10 flex items-center gap-3">
                            <img
                              src={profile.photoUrl || "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=300"}
                              alt="Avatar"
                              referrerPolicy="no-referrer"
                              className="w-12 h-12 rounded-full border-2 border-emerald-500 object-cover"
                            />
                            <div className="min-w-0">
                              <h3 className="text-sm font-bold tracking-wide uppercase leading-tight truncate text-white">{profile.name}</h3>
                              {profile.jobTitle && (
                                <p className="text-[10px] text-slate-300 truncate mt-0.5">
                                  {profile.jobTitle} {profile.company ? `@ ${profile.company}` : ''}
                                </p>
                              )}
                            </div>
                          </div>

                          <div className="relative z-10 flex items-end justify-between">
                            <span className="text-[9px] font-mono text-slate-400">{profile.email || "hoangviet.digital@gmail.com"}</span>
                            <span className="text-[10px] text-white/50 font-bold uppercase tracking-wider">SMART CARD</span>
                          </div>
                        </div>

                        {/* Interactive action chip */}
                        <div className="bg-slate-100 p-2.5 rounded-xl border border-slate-200">
                          <p className="text-[10px] leading-relaxed text-slate-600 block">
                            <strong>Mô tả cá nhân:</strong> {profile.bio || "Chưa có lời giới thiệu bản thân."}
                          </p>
                        </div>

                        {/* Contact details list */}
                        <div className="space-y-2">
                          <span className="text-[10px] text-slate-500 font-bold uppercase tracking-wide">Thông tin liên lạc</span>

                          <div className="grid grid-cols-2 gap-2">
                            {profile.phoneNumber && (
                              <div className="bg-white p-2 rounded-xl border border-slate-200 flex items-center gap-2">
                                <Phone className="w-3.5 h-3.5 text-emerald-600 flex-shrink-0" />
                                <div className="min-w-0">
                                  <span className="text-[8px] text-slate-400 block font-medium">ĐIỆN THOẠI</span>
                                  <span className="text-[10px] font-bold text-slate-700 truncate block">{profile.phoneNumber}</span>
                                </div>
                              </div>
                            )}
                            {profile.email && (
                              <div className="bg-white p-2 rounded-xl border border-slate-200 flex items-center gap-2">
                                <Mail className="w-3.5 h-3.5 text-emerald-600 flex-shrink-0" />
                                <div className="min-w-0">
                                  <span className="text-[8px] text-slate-400 block font-medium">EMAIL</span>
                                  <span className="text-[10px] font-bold text-slate-700 truncate block">{profile.email}</span>
                                </div>
                              </div>
                            )}
                            {profile.address && (
                              <div className="bg-white p-2 rounded-xl border border-slate-200 flex items-center gap-2 col-span-2">
                                <MapPin className="w-3.5 h-3.5 text-emerald-600 flex-shrink-0" />
                                <div className="min-w-0">
                                  <span className="text-[8px] text-slate-400 block font-medium">ĐỊA CHỈ THƯỜNG TRÚ</span>
                                  <span className="text-[10px] font-bold text-slate-700 truncate block">{profile.address}</span>
                                </div>
                              </div>
                            )}
                          </div>
                        </div>

                        {/* Custom links rendering */}
                        {profile.customLinks.length > 0 && (
                          <div className="space-y-2 pt-1 border-t border-slate-100">
                            <span className="text-[10px] text-slate-500 font-bold uppercase tracking-wide">Mạng xã hội hoạt động</span>
                            <div className="flex flex-wrap gap-1.5">
                              {profile.customLinks.map((lnk) => (
                                <span
                                  key={lnk.id}
                                  className="px-2.5 py-1 bg-white hover:bg-slate-100 border border-slate-200 rounded-full text-[10px] text-slate-700 font-semibold flex items-center gap-1 transition shadow-sm cursor-pointer"
                                  onClick={() => showToast(`Cổng chuyển kết nối tới ${lnk.platform}: ${lnk.value}`)}
                                >
                                  <span className="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>
                                  {lnk.platform}: <span className="font-normal text-slate-500 truncate max-w-[80px]">{lnk.value}</span>
                                </span>
                              ))}
                            </div>
                          </div>
                        )}

                        {/* 2. ACTIONS EXPORT TRIGGER */}
                        <div className="mt-auto pt-3 border-t border-slate-100">
                          <button
                            onClick={() => setShowActionSheet(true)}
                            className="w-full py-2.5 bg-emerald-700 hover:bg-emerald-800 active:bg-emerald-900 text-white rounded-lg font-semibold text-xs transition flex items-center justify-center gap-2 shadow-sm"
                          >
                            <Share2 className="w-4 h-4" />
                            Xem &amp; Xuất bản danh thiếp
                          </button>
                        </div>
                      </div>
                    )}
                  </div>
                )}

                {/* B. SHARE TAB */}
                {activeTab === 'share' && (
                  <div className="flex-1 flex flex-col gap-4 text-xs">
                    <h3 className="text-base font-bold text-slate-900">Chia sẻ Thẻ Thông Minh</h3>
                    <p className="text-[11px] text-slate-500 leading-relaxed">
                      Sử dụng hệ thống mã QR hoặc kết nối một chạm NFC để chia sẻ nhanh danh thiếp cá nhân của bạn với bất kỳ thiết bị nào khác.
                    </p>

                    <div className="bg-slate-950 p-4 rounded-2xl border border-slate-800 text-white flex flex-col items-center justify-center gap-3 shadow-lg flex-1 py-6">
                      <div className="bg-white p-3 rounded-xl shadow-md border border-slate-100">
                        {/* Interactive SVG QR Code */}
                        <QRCodeSVG
                          id="qr-svg-sim"
                          value={`https://yourcardapp.com/profile/${profile.id}`}
                          size={150}
                          level="H"
                          imageSettings={{
                            src: profile.photoUrl || "",
                            x: undefined,
                            y: undefined,
                            height: 24,
                            width: 24,
                            excavate: true,
                          }}
                        />
                      </div>
                      <span className="text-[10px] tracking-widest text-emerald-400 uppercase font-mono mt-1">MÃ QR DUY NHẤT CỦA BẠN</span>
                      <p className="text-[10px] text-slate-400 text-center max-w-[200px]">
                        Quét mã này bằng camera điện thoại của đối phương để mở trực tiếp danh bạ.
                      </p>

                      <button
                        onClick={handleDownloadQRImage}
                        className="flex items-center gap-1 text-[10px] text-slate-200 bg-slate-850 border border-slate-800 px-3 py-1.5 rounded hover:bg-slate-800 transition"
                      >
                        <Download className="w-3 h-3 text-emerald-400" />
                        Tải hình ảnh QR
                      </button>
                    </div>

                    <div className="bg-emerald-50 border border-emerald-100 p-3 rounded-xl flex gap-3 text-emerald-800">
                      <SmartphoneNfc className="w-10 h-10 text-emerald-600 flex-shrink-0 animate-bounce" />
                      <div>
                        <h4 className="text-[11px] font-bold">NFC Sẵn Sàng (Sử dụng 1 chạm)</h4>
                        <p className="text-[9px] leading-relaxed text-emerald-700 mt-0.5">
                          Chạm điện thoại của bạn vào mặt sau điện thoại của đối phương. Đầu đọc NFC tự động tải file VCF được cấu hình.
                        </p>
                      </div>
                    </div>
                  </div>
                )}

                {/* C. SMART CONTACTS RECIPES */}
                {activeTab === 'contacts' && (
                  <div className="flex-1 flex flex-col gap-3 text-xs">
                    <div className="flex items-center justify-between">
                      <div>
                        <h3 className="text-base font-bold text-slate-900 leading-tight">Danh bạ thông minh</h3>
                        <span className="text-[9px] text-slate-500 font-medium block">Room Database Persistence ({filteredContacts.length} bản ghi)</span>
                      </div>
                      <button
                        onClick={() => setShowAddContactDialog(true)}
                        className="p-1 px-2.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded text-[10px] font-bold flex items-center gap-1 transition"
                      >
                        <UserPlus className="w-3.5 h-3.5" />
                        Thêm
                      </button>
                    </div>

                    {/* Search Contact list */}
                    <div className="relative">
                      <input
                        type="text"
                        value={searchQuery}
                        onChange={e => setSearchQuery(e.target.value)}
                        placeholder="Tìm kiếm liên hệ..."
                        className="w-full text-[11px] pl-8 pr-3 py-1.5 border border-slate-200 rounded-full focus:ring-1 focus:ring-emerald-500 outline-none text-slate-800 bg-white"
                      />
                      <Search className="w-3.5 h-3.5 text-slate-400 absolute left-3 top-1/2 transform -translate-y-1/2" />
                    </div>

                    {/* Contacts lazycolumn view */}
                    <div className="flex-1 max-h-[350px] overflow-y-auto space-y-2 pr-1 pt-1">
                      {filteredContacts.length === 0 ? (
                        <div className="py-8 text-center text-slate-400 bg-white rounded-xl border border-slate-200 text-[11px]">
                          Không tìm thấy liên hệ trùng khớp!
                        </div>
                      ) : (
                        filteredContacts.map(c => (
                          <div key={c.id} className="bg-white p-2.5 rounded-xl border border-slate-200 flex items-center justify-between hover:bg-slate-50 select-none shadow-sm">
                            <div className="flex items-center gap-2">
                              <div className="w-8 h-8 rounded-full bg-slate-100 flex items-center justify-center font-bold text-emerald-700 border border-slate-200 text-[11px]">
                                {c.name.charAt(0).toUpperCase()}
                              </div>
                              <div className="min-w-0">
                                <h4 className="font-bold text-slate-800 text-[11px] truncate leading-snug">{c.name}</h4>
                                <span className="text-[10px] text-slate-400 font-mono italic block">{c.phone}</span>
                              </div>
                            </div>
                            <div className="flex flex-col items-end gap-0.5 text-slate-400">
                              <span className="text-[9px] bg-emerald-50 text-emerald-700 font-bold px-1.5 rounded">{c.email.substring(0, 15)}...</span>
                            </div>
                          </div>
                        ))
                      )}
                    </div>
                  </div>
                )}

                {/* D. ANALYTICS STATS */}
                {activeTab === 'analytics' && (
                  <div className="flex-1 flex flex-col gap-4 text-xs">
                    <div>
                      <h3 className="text-base font-bold text-slate-900 leading-tight">Phân tích tương tác</h3>
                      <p className="text-[10px] text-slate-400 mt-0.5 description leading-relaxed">Luồng đo lường số lượt truy cập NFC, quét QR và lưu danh bạ hàng tuần.</p>
                    </div>

                    <div className="grid grid-cols-3 gap-2">
                      <div className="bg-white p-2.5 rounded-xl border border-slate-200 text-center shadow-sm">
                        <span className="text-[8px] font-bold text-slate-400 block tracking-wide">LUỢT XEM</span>
                        <span className="text-sm font-bold text-slate-800 block mt-0.5">523</span>
                        <span className="text-[8px] font-bold text-emerald-600 block mt-0.5">+14% tuần này</span>
                      </div>
                      <div className="bg-white p-2.5 rounded-xl border border-slate-200 text-center shadow-sm">
                        <span className="text-[8px] font-bold text-slate-400 block tracking-wide">CLICKS LINK</span>
                        <span className="text-sm font-bold text-slate-800 block mt-0.5">369</span>
                        <span className="text-[8px] font-bold text-emerald-600 block mt-0.5">+19% tuần này</span>
                      </div>
                      <div className="bg-white p-2.5 rounded-xl border border-slate-200 text-center shadow-sm">
                        <span className="text-[8px] font-bold text-slate-400 block tracking-wide">ĐÃ LƯU VCF</span>
                        <span className="text-sm font-bold text-slate-800 block mt-0.5">160</span>
                        <span className="text-[8px] font-bold text-emerald-600 block mt-0.5">+23% tuần này</span>
                      </div>
                    </div>

                    {/* Chart simulation layout */}
                    <div className="bg-white rounded-xl border border-slate-200 p-2.5 flex-1 flex flex-col shadow-sm max-h-[220px]">
                      <span className="text-[10px] text-slate-500 font-bold mb-3 uppercase tracking-wider block">Biểu đồ lượt xem ngày trong tuần</span>

                      <div className="flex-1 flex items-end justify-between gap-1 h-[120px] pt-4 px-2">
                        {chartData.map((d, index) => {
                          const maxPercentage = Math.max(...chartData.map(cd => cd.views));
                          const heightPct = (d.views / maxPercentage) * 100;
                          return (
                            <div key={index} className="flex-1 flex flex-col items-center gap-1">
                              <span className="text-[8px] font-semibold text-slate-400 font-mono">{d.views}</span>
                              <div
                                className="w-full bg-emerald-600 hover:bg-emerald-700 rounded-t-sm transition-all duration-300 shadow-sm"
                                style={{ height: `${Math.max(10, heightPct)}%` }}
                              ></div>
                              <span className="text-[9px] font-bold text-slate-500">{d.date}</span>
                            </div>
                          );
                        })}
                      </div>
                    </div>
                  </div>
                )}

                {/* E. SETTINGS TAB */}
                {activeTab === 'settings' && (
                  <div className="flex-1 flex flex-col gap-3 text-xs">
                    <h3 className="text-base font-bold text-slate-900 leading-tight">Cài đặt ứng dụng</h3>
                    <span className="text-[9px] text-slate-500 font-semibold uppercase tracking-wider block">Thiết lập tài khoản</span>

                    {/* User Profile bar */}
                    <div className="bg-white p-3 rounded-2xl border border-slate-200 flex items-center gap-3">
                      <img
                        src={profile.photoUrl || "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=300"}
                        alt="Profile"
                        referrerPolicy="no-referrer"
                        className="w-12 h-12 rounded-full object-cover border border-slate-200"
                      />
                      <div className="min-w-0">
                        <h4 className="font-bold text-slate-800 text-[12px] truncate leading-tight">{profile.name}</h4>
                        <span className="text-[10px] text-slate-400 block truncate mt-0.5">{profile.email || "hoangviet.digital@gmail.com"}</span>
                        <span className="text-[9px] text-emerald-700 bg-emerald-50 border border-emerald-100 font-bold px-1.5 py-0.2 rounded mt-1 inline-block uppercase">Đăng nhập qua {profile.provider}</span>
                      </div>
                    </div>

                    <div className="space-y-1">
                      <span className="text-[9px] text-slate-400 font-bold uppercase tracking-wider block mb-1">Cơ chế quản lý</span>

                      <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden divide-y divide-slate-100">
                        <div className="p-3 flex items-center justify-between hover:bg-slate-50 select-none cursor-pointer" onClick={() => showToast("Bảo mật dữ liệu chuẩn mã hóa AES-256")}>
                          <span className="text-slate-700 font-medium text-[11px]">Chính sách bảo mật</span>
                          <ChevronRight className="w-3.5 h-3.5 text-slate-400" />
                        </div>
                        <div className="p-3 flex items-center justify-between hover:bg-slate-50 select-none cursor-pointer" onClick={() => showToast("Đã kích hoạt đồng bộ thông đồng bộ SharedPreferences")}>
                          <span className="text-slate-700 font-medium text-[11px]">Cơ sở dữ liệu thẻ cục bộ</span>
                          <span className="text-[9px] bg-slate-100 text-slate-500 font-bold px-1.5 py-0.5 rounded">SHARED_PREF</span>
                        </div>
                      </div>
                    </div>

                    <button
                      onClick={() => {
                        setProfile({
                          id: "",
                          name: "Khách",
                          email: "",
                          photoUrl: null,
                          provider: "Đăng xuất",
                          cccd: "",
                          dob: "",
                          address: "",
                          phoneNumber: "",
                          jobTitle: "",
                          company: "",
                          bio: "",
                          customLinks: []
                        });
                        showToast("Đã đăng xuất tài khoản và xóa dữ liệu cache!");
                        setActiveTab('card');
                      }}
                      className="w-full py-2.5 mt-auto bg-rose-50 border border-rose-100 text-rose-600 hover:bg-rose-100 rounded-xl font-bold text-xs transition flex items-center justify-center gap-1.5"
                    >
                      <LogOut className="w-4 h-4" />
                      Đăng xuất tài khoản
                    </button>

                    <div className="text-center text-slate-400 text-[9px] leading-tight mt-2 select-none">
                      <span>Phiên bản v1.2.0 · TAP CARD LTD</span>
                    </div>
                  </div>
                )}

              </div>

              {/* SIMULATED ANDROID NAVIGATION SYSTEM BAR (BOTTOM) */}
              <div className="h-14 border-t border-slate-200/80 flex items-center justify-between px-1 text-slate-600 bg-white rounded-b-2xl mx-[-16px] mb-[-16px] z-10 select-none shrink-0">
                <button
                  onClick={() => { setActiveTab('card'); setIsEditMode(false); }}
                  className={`flex-1 flex flex-col items-center justify-center gap-0.5 h-full ${activeTab === 'card' ? 'text-emerald-700' : 'hover:text-slate-800'}`}
                >
                  <CreditCard className="w-5 h-5" />
                  <span className="text-[9px] font-bold">Thẻ</span>
                </button>
                <button
                  onClick={() => { setActiveTab('share'); setIsEditMode(false); }}
                  className={`flex-1 flex flex-col items-center justify-center gap-0.5 h-full ${activeTab === 'share' ? 'text-emerald-700' : 'hover:text-slate-800'}`}
                >
                  <Share2 className="w-5 h-5" />
                  <span className="text-[9px] font-bold">Chia sẻ</span>
                </button>
                <button
                  onClick={() => { setActiveTab('contacts'); setIsEditMode(false); }}
                  className={`flex-1 flex flex-col items-center justify-center gap-0.5 h-full ${activeTab === 'contacts' ? 'text-emerald-700' : 'hover:text-slate-800'}`}
                >
                  <Users className="w-5 h-5" />
                  <span className="text-[9px] font-bold">Danh bạ</span>
                </button>
                <button
                  onClick={() => { setActiveTab('analytics'); setIsEditMode(false); }}
                  className={`flex-1 flex flex-col items-center justify-center gap-0.5 h-full ${activeTab === 'analytics' ? 'text-emerald-700' : 'hover:text-slate-800'}`}
                >
                  <BarChart3 className="w-5 h-5" />
                  <span className="text-[9px] font-bold">Thống kê</span>
                </button>
                <button
                  onClick={() => { setActiveTab('settings'); setIsEditMode(false); }}
                  className={`flex-1 flex flex-col items-center justify-center gap-0.5 h-full ${activeTab === 'settings' ? 'text-emerald-700' : 'hover:text-slate-800'}`}
                >
                  <Settings className="w-5 h-5" />
                  <span className="text-[9px] font-bold">Cài đặt</span>
                </button>
              </div>

            </div>

            {/* Simulated Android Home Indicator Pill */}
            <div className="h-4 flex items-center justify-center">
              <div className="w-28 h-1 bg-slate-700 rounded-full"></div>
            </div>

            {/* ACTION SHEET DIALOG (XEM & XUẤT THẺ) PREVIEW SCREEN */}
            <AnimatePresence>
              {showActionSheet && (
                <motion.div
                  initial={{ opacity: 0 }}
                  animate={{ opacity: 1 }}
                  exit={{ opacity: 0 }}
                  className="absolute inset-0 bg-slate-900/50 z-40 rounded-[34px] flex items-end"
                  onClick={() => setShowActionSheet(false)}
                >
                  <motion.div
                    initial={{ y: 200 }}
                    animate={{ y: 0 }}
                    exit={{ y: 200 }}
                    transition={{ type: "spring", damping: 25, stiffness: 350 }}
                    className="w-full bg-white rounded-t-[24px] p-4 text-slate-900 pb-6 flex flex-col gap-3 shadow-2xl"
                    onClick={e => e.stopPropagation()}
                  >
                    {/* Header */}
                    <div className="flex items-center justify-between pb-2 border-b border-slate-100">
                      <h4 className="text-xs font-extrabold text-slate-800 uppercase tracking-wide">Tùy chọn Xuất Danh Thiếp</h4>
                      <button
                        onClick={() => setShowActionSheet(false)}
                        className="text-slate-400 hover:text-slate-600 text-xs font-bold"
                      >
                        Đóng
                      </button>
                    </div>

                    <p className="text-[10px] text-slate-500 leading-normal">
                      Mô phỏng hành động xuất thẻ trong hệ sinh thái Android SDK. Dữ liệu thực sự được chuyển hóa thành file tương ứng trên máy tính của bạn:
                    </p>

                    {/* Options list */}
                    <div className="space-y-1">
                      <button
                        onClick={() => {
                          setShowActionSheet(false);
                          handleDownloadVCF();
                        }}
                        className="w-full p-2.5 hover:bg-slate-50 border border-slate-100 rounded-xl flex items-center gap-2.5 transition text-left"
                      >
                        <div className="p-1.5 bg-emerald-50 text-emerald-700 rounded-lg">
                          <FileDown className="w-4 h-4" />
                        </div>
                        <div>
                          <span className="text-[11px] font-bold text-slate-800 block">Xuất file danh bạ (VCF)</span>
                          <span className="text-[9px] text-slate-400 block mt-0.5">Xuất file danh thiếp chuẩn hóa VCF tải trực tiếp</span>
                        </div>
                      </button>

                      <button
                        onClick={() => {
                          setShowActionSheet(false);
                          setActiveTab('share');
                        }}
                        className="w-full p-2.5 hover:bg-slate-50 border border-slate-100 rounded-xl flex items-center gap-2.5 transition text-left"
                      >
                        <div className="p-1.5 bg-indigo-50 text-indigo-700 rounded-lg">
                          <QrCode className="w-4 h-4" />
                        </div>
                        <div>
                          <span className="text-[11px] font-bold text-slate-800 block">Tải/Xem mã QR Code</span>
                          <span className="text-[9px] text-slate-400 block mt-0.5">Tiếp cận không chạm, hiển thị mã QR kèm download ảnh</span>
                        </div>
                      </button>
                    </div>
                  </motion.div>
                </motion.div>
              )}
            </AnimatePresence>

            {/* CONTACT ADD DIALOG PREVIEW SCREEN */}
            <AnimatePresence>
              {showAddContactDialog && (
                <motion.div
                  initial={{ opacity: 0 }}
                  animate={{ opacity: 1 }}
                  exit={{ opacity: 0 }}
                  className="absolute inset-0 bg-slate-900/50 z-40 rounded-[34px] flex items-center justify-center px-4"
                  onClick={() => setShowAddContactDialog(false)}
                >
                  <motion.div
                    initial={{ scale: 0.9, opacity: 0 }}
                    animate={{ scale: 1, opacity: 1 }}
                    exit={{ scale: 0.9, opacity: 0 }}
                    className="bg-white rounded-2xl p-4 text-slate-900 shadow-2xl w-full max-w-[280px]"
                    onClick={e => e.stopPropagation()}
                  >
                    <h4 className="text-xs font-bold text-slate-900 mb-3 border-b border-slate-100 pb-1">Thêm liên hệ mới</h4>

                    <div className="space-y-2 text-left">
                      <div>
                        <label className="text-[8px] font-bold text-slate-400 block mb-0.5 uppercase">Họ và Tên *</label>
                        <input
                          type="text"
                          value={newContactName}
                          onChange={e => setNewContactName(e.target.value)}
                          placeholder="Ví dụ: Hoàng Tuấn Anh"
                          className="w-full text-[10px] p-1.5 border border-slate-200 rounded outline-none"
                        />
                      </div>
                      <div>
                        <label className="text-[8px] font-bold text-slate-400 block mb-0.5 uppercase">Số điện thoại *</label>
                        <input
                          type="text"
                          value={newContactPhone}
                          onChange={e => setNewContactPhone(e.target.value)}
                          placeholder="Nhập số điện thoại..."
                          className="w-full text-[10px] p-1.5 border border-slate-200 rounded outline-none"
                        />
                      </div>
                      <div>
                        <label className="text-[8px] font-bold text-slate-400 block mb-0.5 uppercase">Email</label>
                        <input
                          type="email"
                          value={newContactEmail}
                          onChange={e => setNewContactEmail(e.target.value)}
                          placeholder="user@corp.com"
                          className="w-full text-[10px] p-1.5 border border-slate-200 rounded outline-none"
                        />
                      </div>
                    </div>

                    <div className="flex gap-2 mt-4">
                      <button
                        onClick={() => setShowAddContactDialog(false)}
                        className="flex-1 py-1.5 bg-slate-150 text-slate-500 rounded text-[10px] hover:bg-slate-200 transition"
                      >
                        Hủy bỏ
                      </button>
                      <button
                        onClick={handleAddContact}
                        className="flex-1 py-1.5 bg-emerald-600 text-white rounded text-[10px] hover:bg-emerald-700 transition font-bold"
                      >
                        Thêm mới
                      </button>
                    </div>
                  </motion.div>
                </motion.div>
              )}
            </AnimatePresence>

          </div>
        </section>

        {/* =========================================================
            SECTION C: RIGHT COLUMN - DEVELOPER TERMINAL & CODE EXPORTER
            ========================================================= */}
        <section className="lg:col-span-7 bg-slate-950 border border-slate-800 rounded-2xl overflow-hidden shadow-xl flex flex-col h-[740px] sticky top-24">

          {/* Header Bar */}
          <div className="bg-slate-900 px-4 py-3 border-b border-slate-800 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <div className="flex gap-1.5">
                <span className="w-3 h-3 rounded-full bg-rose-500 block"></span>
                <span className="w-3 h-3 rounded-full bg-amber-500 block"></span>
                <span className="w-3 h-3 rounded-full bg-emerald-500 block"></span>
              </div>
              <span className="text-xs text-slate-400 font-mono font-medium ml-2 flex items-center gap-1.5">
                <Code className="w-3.5 h-3.5 text-indigo-400" />
                Jetpack Compose Studio (Android Copy Center)
              </span>
            </div>

            <div className="flex items-center gap-1 bg-slate-950 p-0.5 rounded-lg border border-slate-800">
              <button
                onClick={() => setActiveCodeTab('review')}
                className={`px-3 py-1 text-[11px] font-semibold rounded-md transition ${activeCodeTab === 'review' ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white'}`}
              >
                Code Review
              </button>
              <button
                onClick={() => setActiveCodeTab('activity')}
                className={`px-3 py-1 text-[11px] font-semibold rounded-md transition ${activeCodeTab === 'activity' ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white'}`}
              >
                MainActivity.kt
              </button>
              <button
                onClick={() => setActiveCodeTab('utils')}
                className={`px-3 py-1 text-[11px] font-semibold rounded-md transition ${activeCodeTab === 'utils' ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white'}`}
              >
                Utils.kt
              </button>
              <button
                onClick={() => setActiveCodeTab('build')}
                className={`px-3 py-1 text-[11px] font-semibold rounded-md transition ${activeCodeTab === 'build' ? 'bg-indigo-600 text-white' : 'text-slate-400 hover:text-white'}`}
              >
                Config &amp; Lib
              </button>
            </div>
          </div>

          {/* Code Render Body */}
          <div className="flex-1 overflow-y-auto p-4 md:p-5 font-mono text-xs leading-relaxed text-slate-300">

            {/* TAB 1: CODE REVIEW AND BUGS EXPLAINED */}
            {activeCodeTab === 'review' && (
              <div className="space-y-5 text-slate-300 font-sans">
                <div className="bg-amber-500/10 border border-amber-500/20 rounded-xl p-4 flex items-start gap-3">
                  <AlertCircle className="w-5 h-5 text-amber-500 mt-0.5 flex-shrink-0" />
                  <div>
                    <h4 className="text-sm font-bold text-amber-400">Kết quả Kiểm tra Mã nguồn cũ (Code Audit)</h4>
                    <p className="text-xs text-slate-400 mt-1 leading-relaxed">
                      Tôi đã thực thi rà soát chi tiết mã nguồn màn hình Thẻ và Phát hiện <strong>{androidReviewReport.bugs.length} lỗ hổng lỗi logic kĩ thuật ẩn</strong>. Nếu chạy trực tiếp trên các dòng máy Android đời mới sẽ có khả năng gây treo ứng dụng (ANR/Crash) hoặc lỗi rò rỉ bảo mật.
                    </p>
                  </div>
                </div>

                <div className="space-y-4">
                  {androidReviewReport.bugs.map((bug, index) => (
                    <div key={index} className="bg-slate-900 border border-slate-800 rounded-xl p-4 relative overflow-hidden group">
                      <div className="absolute right-0 top-0 w-8 h-8 flex items-center justify-center font-bold font-mono text-slate-800 text-[24px]">
                        0{index + 1}
                      </div>
                      <div className="flex items-center gap-2">
                        <span className="w-1.5 h-6 bg-rose-500 rounded-full"></span>
                        <h5 className="font-extrabold text-slate-200 text-sm">{bug.title}</h5>
                      </div>
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mt-3 pt-3 border-t border-slate-800 text-xs">
                        <div>
                          <span className="text-[10px] font-bold text-rose-400 block uppercase tracking-wide">Chi tiết Lỗi:</span>
                          <p className="text-slate-400 mt-1 leading-relaxed">{bug.description}</p>
                        </div>
                        <div>
                          <span className="text-[10px] font-bold text-emerald-400 block uppercase tracking-wide">Giải pháp Đã sửa:</span>
                          <p className="text-slate-400 mt-1 leading-relaxed">{bug.fix}</p>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>

                <div className="bg-slate-900 border border-indigo-500/20 rounded-xl p-4 flex items-center justify-between">
                  <div>
                    <p className="text-xs text-indigo-300 font-semibold">Tất cả các lỗi này đều đã được khắc phục hoàn hảo trong tệp MainActivity.kt và Utils.kt bên cạnh!</p>
                    <p className="text-[11px] text-slate-500 mt-0.5">Vui lòng click các tab bên phải để lấy code sạch.</p>
                  </div>
                  <button
                    onClick={() => setActiveCodeTab('activity')}
                    className="p-2 py-1.5 bg-indigo-600 hover:bg-indigo-700 rounded text-[11px] text-white font-bold flex items-center gap-1 transition"
                  >
                    Xem Code <ChevronRight className="w-3.5 h-3.5" />
                  </button>
                </div>
              </div>
            )}

            {/* TAB 2: MAINACTIVITY CODE */}
            {activeCodeTab === 'activity' && (
              <div className="relative">
                <div className="absolute right-2 top-2 z-10">
                  <button
                    onClick={() => triggerCopy(mainActivityCode, "MainActivity.kt")}
                    className="bg-indigo-600 hover:bg-indigo-700 active:bg-indigo-800 text-white rounded text-[10px] font-extrabold p-2 px-3 flex items-center gap-1.5 transition"
                  >
                    <Copy className="w-3 h-3" />
                    Copy MainActivity.kt
                  </button>
                </div>

                <div className="bg-slate-950 p-2.5 rounded-xl border border-slate-800 text-slate-400 overflow-x-auto text-[11px] font-mono whitespace-pre-wrap leading-relaxed max-h-[620px]">
                  {/* Syntax highlighting simulation with color codes */}
                  {mainActivityCode.split('\n').map((line, idx) => {
                    let className = "text-slate-300";
                    if (line.startsWith('package ') || line.startsWith('import ')) className = "text-indigo-400";
                    else if (line.includes('//') || line.includes('/*')) className = "text-slate-500 italic";
                    else if (line.includes('data class ') || line.includes('class ') || line.includes('object ') || line.includes('enum class ')) className = "text-emerald-500 font-semibold";
                    else if (line.includes('fun ')) className = "text-amber-400 font-semibold";
                    else if (line.includes('@Composable')) className = "text-purple-400";

                    return (
                      <div key={idx} className={`${className} hover:bg-slate-900/50 px-1`}>
                        <span className="text-slate-600 select-none mr-4 text-right inline-block w-8 font-semibold">{idx+1}</span>
                        {line}
                      </div>
                    );
                  })}
                </div>
              </div>
            )}

            {/* TAB 3: UTILS CODE (VCARD & QR CODE OBJECTS) */}
            {activeCodeTab === 'utils' && (
              <div className="relative">
                <div className="absolute right-2 top-2 z-10">
                  <button
                    onClick={() => triggerCopy(kotlinUtilsCode, "Utils.kt")}
                    className="bg-indigo-600 hover:bg-indigo-700 active:bg-indigo-800 text-white rounded text-[10px] font-extrabold p-2 px-3 flex items-center gap-1.5 transition"
                  >
                    <Copy className="w-3 h-3" />
                    Copy Utils.kt
                  </button>
                </div>

                <div className="bg-slate-950 p-2.5 rounded-xl border border-slate-800 text-slate-400 overflow-x-auto text-[11px] font-mono whitespace-pre-wrap leading-relaxed max-h-[620px]">
                  {kotlinUtilsCode.split('\n').map((line, idx) => {
                    let className = "text-slate-300";
                    if (line.startsWith('package ') || line.startsWith('import ')) className = "text-indigo-400";
                    else if (line.includes('//') || line.includes('/*')) className = "text-slate-500 italic";
                    else if (line.includes('data class ') || line.includes('class ') || line.includes('object ')) className = "text-emerald-500 font-semibold";
                    else if (line.includes('fun ')) className = "text-amber-400 font-semibold";

                    return (
                      <div key={idx} className={`${className} hover:bg-slate-900/50 px-1`}>
                        <span className="text-slate-600 select-none mr-4 text-right inline-block w-8 font-semibold">{idx+1}</span>
                        {line}
                      </div>
                    );
                  })}
                </div>
              </div>
            )}

            {/* TAB 4: CONFIGURATION & DEPENDENCIES */}
            {activeCodeTab === 'build' && (
              <div className="space-y-4">

                {/* Build.gradle */}
                <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden p-4">
                  <div className="flex items-center justify-between mb-2">
                    <span className="text-xs font-bold text-slate-400">1. Thư viện Gradle (build.gradle)</span>
                    <button
                      onClick={() => triggerCopy(gradleCode, "build.gradle")}
                      className="text-indigo-400 hover:text-indigo-300 text-[10px] font-bold flex items-center gap-1"
                    >
                      <Copy className="w-3.5 h-3.5" /> Sao chép
                    </button>
                  </div>
                  <pre className="text-[11px] bg-slate-950 p-3 rounded-lg border border-slate-800 text-indigo-300 overflow-x-auto whitespace-pre">
                    {gradleCode}
                  </pre>
                </div>

                {/* Manifest.xml */}
                <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden p-4">
                  <div className="flex items-center justify-between mb-2">
                    <span className="text-xs font-bold text-slate-400">2. Cấu hình Manifest (FileProvider)</span>
                    <button
                      onClick={() => triggerCopy(manifestProviderCode, "AndroidManifest.xml")}
                      className="text-indigo-400 hover:text-indigo-300 text-[10px] font-bold flex items-center gap-1"
                    >
                      <Copy className="w-3.5 h-3.5" /> Sao chép
                    </button>
                  </div>
                  <pre className="text-[11px] bg-slate-950 p-3 rounded-lg border border-slate-800 text-amber-300 overflow-x-auto whitespace-pre">
                    {manifestProviderCode}
                  </pre>
                </div>

                {/* Filepaths.xml */}
                <div className="bg-slate-900 border border-slate-800 rounded-xl overflow-hidden p-4">
                  <div className="flex items-center justify-between mb-2">
                    <span className="text-xs font-bold text-slate-400">3. Cấu hình quyền chia sẻ tệp (xml/file_paths.xml)</span>
                    <button
                      onClick={() => triggerCopy(filePathsXml, "file_paths.xml")}
                      className="text-indigo-400 hover:text-indigo-300 text-[10px] font-bold flex items-center gap-1"
                    >
                      <Copy className="w-3.5 h-3.5" /> Sao chép
                    </button>
                  </div>
                  <pre className="text-[11px] bg-slate-950 p-3 rounded-lg border border-slate-800 text-emerald-300 overflow-x-auto whitespace-pre">
                    {filePathsXml}
                  </pre>
                </div>

              </div>
            )}

          </div>

          {/* Quick instructions footer */}
          <div className="bg-slate-950 border-t border-slate-800 p-3 px-4 flex items-center justify-between text-[11px] text-slate-500 font-sans">
            <span className="flex items-center gap-1">
              <Info className="w-3.5 h-3.5 text-indigo-400" />
              Sẵn sàng tích hợp Android Studio. Hãy Copy tệp tin tương ứng tương thích Jetpack Compose &amp; Material 3.
            </span>
            <span className="font-mono text-indigo-500/80">Lưu thành công: 200 OK</span>
          </div>

        </section>

      </main>

      {/* 3. SIMULATOR FLOATING OS TOAST NOTICE MAP */}
      <AnimatePresence>
        {toastMessage && (
          <motion.div
            initial={{ opacity: 0, y: 50, scale: 0.9 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            exit={{ opacity: 0, y: 20, scale: 0.9 }}
            className="fixed bottom-6 left-1/2 transform -translate-x-1/2 bg-slate-950/95 border border-emerald-500/30 text-white rounded-xl shadow-2xl px-6 py-3.5 flex items-center gap-3 z-50 max-w-sm backdrop-blur-md"
          >
            <div className="p-1 bg-emerald-500/20 text-emerald-400 rounded-full">
              <Check className="w-4 h-4" />
            </div>
            <p className="text-xs font-medium font-sans text-slate-200">{toastMessage}</p>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}
