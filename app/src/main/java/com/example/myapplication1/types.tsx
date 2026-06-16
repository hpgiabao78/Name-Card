export interface CustomContactLink {
  id: string;
  platform: 'Zalo' | 'Facebook' | 'LinkedIn' | 'Phone' | 'Email' | 'Website' | 'Custom';
  value: string;
}

export interface UserProfile {
  id: string;
  name: string;
  email: string;
  photoUrl: string | null;
  provider: string;
  cccd: string;
  dob: string;
  address: string;
  phoneNumber: string;
  jobTitle: string;
  company: string;
  bio: string;
  customLinks: CustomContactLink[];
}

export interface SmartContact {
  id: number;
  name: string;
  email: string;
  phone: string;
}

export interface InteractionMetric {
  date: string;
  views: number;
  clicks: number;
  saves: number;
}
