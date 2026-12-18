import { create } from 'zustand';
import { persist } from 'zustand/middleware';

export type Education = {
  id: string;
  highestQualification: string;
  university: string;
  branch: string;
  graduationYear: string;
  cgpa: string;
};

export type WorkExperience = {
  id: string;
  companyName: string;
  role: string;
  years: string;
  responsibilities: string;
  currentCompany: boolean;
};

export type StartupIdea = {
  id: string;
  name: string;
  logo: string;
  shortDescription: string;
  fullDescription: string;
  problemStatement: string;
  solution: string;
  industry: string;
  targetUsers: string;
  stage: string;
  requiredSkills: string[];
  hiringProcess: string;
  location: string;
  workType: string;
  openPositions: string;
  deadline: string;
};

interface OnboardingState {
  personalInfo: {
    fullName: string;
    email: string;
    phone: string;
    dob: string;
    gender: string;
    country: string;
    state: string;
    city: string;
    linkedin: string;
    portfolio: string;
    profilePhoto: string;
  };
  education: Education[];
  hasWorkExperience: boolean | null;
  workExperience: WorkExperience[];
  startupIdeas: StartupIdea[];
  skills: string[];
  resume: {
    cv: string;
    portfolioDoc: string;
    github: string;
    linkedin: string;
    portfolio: string;
  };
  setPersonalInfo: (info: Partial<OnboardingState['personalInfo']>) => void;
  setEducation: (education: Education[]) => void;
  setHasWorkExperience: (has: boolean) => void;
  setWorkExperience: (exp: WorkExperience[]) => void;
  setStartupIdeas: (ideas: StartupIdea[]) => void;
  setSkills: (skills: string[]) => void;
  setResume: (resume: Partial<OnboardingState['resume']>) => void;
  resetStore: () => void;
}

export const useOnboardingStore = create<OnboardingState>()(
  persist(
    (set) => ({
      personalInfo: {
        fullName: '',
        email: '',
        phone: '',
        dob: '',
        gender: '',
        country: '',
        state: '',
        city: '',
        linkedin: '',
        portfolio: '',
        profilePhoto: '',
      },
      education: [],
      hasWorkExperience: null,
      workExperience: [],
      startupIdeas: [],
      skills: [],
      resume: {
        cv: '',
        portfolioDoc: '',
        github: '',
        linkedin: '',
        portfolio: '',
      },
      setPersonalInfo: (info) =>
        set((state) => ({ personalInfo: { ...state.personalInfo, ...info } })),
      setEducation: (education) => set({ education }),
      setHasWorkExperience: (hasWorkExperience) => set({ hasWorkExperience }),
      setWorkExperience: (workExperience) => set({ workExperience }),
      setStartupIdeas: (startupIdeas) => set({ startupIdeas }),
      setSkills: (skills) => set({ skills }),
      setResume: (resume) =>
        set((state) => ({ resume: { ...state.resume, ...resume } })),
      resetStore: () => set({
        personalInfo: { fullName: '', email: '', phone: '', dob: '', gender: '', country: '', state: '', city: '', linkedin: '', portfolio: '', profilePhoto: '' },
        education: [],
        hasWorkExperience: null,
        workExperience: [],
        startupIdeas: [],
        skills: [],
        resume: { cv: '', portfolioDoc: '', github: '', linkedin: '', portfolio: '' }
      })
    }),
    {
      name: 'onboarding-storage',
      version: 3,
      migrate: (persistedState: any) => {
        if (persistedState && Array.isArray(persistedState.startupIdeas)) {
          persistedState.startupIdeas = persistedState.startupIdeas.filter(
            (idea: any) => idea?.id !== 'startup-12345'
          );
        }
        return persistedState;
      },
    }
  )
);
