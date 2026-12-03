
import { useEffect, useState } from 'react'
import './App.css'

const API = 'http://localhost:8080'

const initialForm = {
  fullName: '',
  email: '',
  education: '',
  branch: '',
  technicalSkills: '',
  skillProficiency: '',
  interests: '',
  hobbies: '',
  projects: '',
  experience: '',
  preferredWorkEnvironment: '',
  learningPreference: '',
  careerGoal: '',
}

async function request(url, options = {}) {
  const response = await fetch(`${API}${url}`, {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  })

  const text = await response.text()
  let data = null

  try {
    data = text ? JSON.parse(text) : null
  } catch {
    data = text
  }

  if (!response.ok) {
    const message =
      typeof data === 'string'
        ? data
        : data?.message || data?.error || `Request failed (${response.status})`

    throw new Error(message)
  }

  return data
}

function App() {
  const [form, setForm] = useState(initialForm)
  const [profile, setProfile] = useState(null)
  const [recommendations, setRecommendations] = useState([])
  const [selectedCareer, setSelectedCareer] = useState(null)
  const [skillGap, setSkillGap] = useState(null)
  const [roadmap, setRoadmap] = useState(null)
  const [loading, setLoading] = useState(false)
  const [detailsLoading, setDetailsLoading] = useState(false)
  const [error, setError] = useState('')
  const [activeTab, setActiveTab] = useState('profile')
  const [isEditing, setIsEditing] = useState(false)

useEffect(() => {
  async function restoreProfile() {
    const savedId = localStorage.getItem('careerdna_profile_id')

    if (!savedId) return

    setLoading(true)
    setError('')

    try {
      // Retrieve the saved student profile from the backend
      const savedProfile = await request(`/api/profiles/${savedId}`)

      setProfile(savedProfile)

      // Retrieve recommendations for that student
      const careerData = await request(
        `/api/recommendations/${savedId}`
      )

      
const careerList = Array.isArray(careerData) ? careerData : []

setRecommendations(careerList)

const savedCareerTitle = localStorage.getItem(
  'careerdna_selected_career'
)

const previousCareer = careerList.find(
  (career) => career.careerTitle === savedCareerTitle
)

if (previousCareer) {
  setSelectedCareer(previousCareer)
  setDetailsLoading(true)

  const careerQuery = encodeURIComponent(
    previousCareer.careerTitle
  )

  try {
    const [gapData, roadmapData] = await Promise.all([
      request(
        `/api/skill-gaps/${savedId}?career=${careerQuery}`
      ),
      request(
        `/api/roadmap/${savedId}?career=${careerQuery}`
      ),
    ])

    setSkillGap(gapData)
    setRoadmap(roadmapData)
    const lastActiveTab = localStorage.getItem('careerdna_active_tab')

setActiveTab(
  lastActiveTab === 'roadmap' ? 'roadmap' : 'careers'
)
  } catch (err) {
    setActiveTab('careers')
    localStorage.setItem('careerdna_active_tab', 'careers')
    setError(err.message || 'Could not restore the roadmap.')
  } finally {
    setDetailsLoading(false)
  }
} else {
  setSelectedCareer(null)
  setSkillGap(null)
  setRoadmap(null)
  setActiveTab('careers')
}

    } catch (err) {
      localStorage.removeItem('careerdna_profile_id')
      setProfile(null)
      setRecommendations([])
      setActiveTab('profile')
      setError('Could not restore your previous profile. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  restoreProfile()
}, [])


  function handleChange(event) {
    const { name, value } = event.target
    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))
  }


function handleEditProfile() {
  if (!profile) return

  setForm({
    fullName: profile.fullName ?? '',
    email: profile.email ?? '',
    education: profile.education ?? '',
    branch: profile.branch ?? '',
    technicalSkills: profile.technicalSkills ?? '',
    skillProficiency: profile.skillProficiency ?? '',
    interests: profile.interests ?? '',
    hobbies: profile.hobbies ?? '',
    projects: profile.projects ?? '',
    experience: profile.experience ?? '',
    preferredWorkEnvironment: profile.preferredWorkEnvironment ?? '',
    learningPreference: profile.learningPreference ?? '',
    careerGoal: profile.careerGoal ?? '',
  })

  setIsEditing(true)
  setError('')
  setActiveTab('profile')
}
 

async function handleProfileSubmit(event) {
  event.preventDefault()
  setLoading(true)
  setError('')

  try {
    const isUpdate = Boolean(profile?.id)

    const savedProfile = await request(
      isUpdate ? `/api/profiles/${profile.id}` : '/api/profiles',
      {
        method: isUpdate ? 'PUT' : 'POST',
        body: JSON.stringify(form),
      }
    )

    if (!savedProfile?.id) {
      throw new Error('Profile was saved, but the response did not contain an ID.')
    }

    setProfile(savedProfile)
    localStorage.setItem('careerdna_profile_id', savedProfile.id)

    // Clear old career selection because the profile has changed
    localStorage.removeItem('careerdna_selected_career')

    setSelectedCareer(null)
    setSkillGap(null)
    setRoadmap(null)
    setIsEditing(false)

    // Generate fresh recommendations using updated profile data
    const careerData = await request(
      `/api/recommendations/${savedProfile.id}`
    )

    setRecommendations(
      Array.isArray(careerData) ? careerData : []
    )

    setActiveTab('careers')

  } catch (err) {
    setError(err.message || 'Unable to save profile. Please try again.')
  } finally {
    setLoading(false)
  }
}


  async function handleCareerSelect(career) {
    if (!profile?.id) return

    setSelectedCareer(career)
    localStorage.setItem('careerdna_selected_career', career.careerTitle)
    setSkillGap(null)
    setRoadmap(null)
    setDetailsLoading(true)
    setError('')
    setActiveTab('roadmap')
    localStorage.setItem('careerdna_active_tab', 'roadmap')

    const careerQuery = encodeURIComponent(career.careerTitle)

    try {
      const [gapData, roadmapData] = await Promise.all([
        request(
          `/api/skill-gaps/${profile.id}?career=${careerQuery}`
        ),
        request(
          `/api/roadmap/${profile.id}?career=${careerQuery}`
        ),
      ])

      setSkillGap(gapData)
      setRoadmap(roadmapData)
    } catch (err) {
      setError(err.message || 'Unable to load career details.')
    } finally {
      setDetailsLoading(false)
    }
  }

  function startNewProfile() {
    localStorage.removeItem('careerdna_profile_id')
    localStorage.removeItem('careerdna_selected_career')
    setIsEditing(false)
    setProfile(null)
    setRecommendations([])
    setSelectedCareer(null)
    setSkillGap(null)
    setRoadmap(null)
    setForm(initialForm)
    setError('')
    setActiveTab('profile')
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="brand">
          <div className="brand-mark">C</div>
          <div>
            <h2>CareerDNA</h2>
            <span>Discover your direction</span>
          </div>
        </div>

        <nav className="navigation">
          <button
            className={activeTab === 'profile' ? 'nav-link active' : 'nav-link'}
            onClick={() => setActiveTab('profile')}
          >
            My Profile
          </button>
          <button
            className={activeTab === 'careers' ? 'nav-link active' : 'nav-link'}
            onClick={() => {
  if (profile) {
    localStorage.setItem('careerdna_active_tab', 'careers')
    setActiveTab('careers')
  }
}}
            disabled={!profile}
          >
            Career Discovery
          </button>
          <button
            className={activeTab === 'roadmap' ? 'nav-link active' : 'nav-link'}
            onClick={() => {
  if (selectedCareer) {
    localStorage.setItem('careerdna_active_tab', 'roadmap')
    setActiveTab('roadmap')
  }
}}
            disabled={!selectedCareer}
          >
            My Roadmap
          </button>
        </nav>

        {profile && (
  <div className="header-actions">
    <button
      className="outline-button"
      onClick={handleEditProfile}
    >
      Edit Profile
    </button>

    <button
      className="outline-button"
      onClick={startNewProfile}
    >
      New Profile
    </button>
  </div>
)}
      </header>

      <main className="main-content">
        <section className="welcome-section">
          <div className="eyebrow">YOUR CAREER JOURNEY STARTS HERE</div>
          <h1>Build a career path that <span>fits you.</span></h1>
          <p>
            Understand your strengths, explore suitable career paths,
            identify skill gaps and get a learning roadmap built around you.
          </p>
        </section>

        {error && (
          <div className="error-message" role="alert">
            <strong>Something went wrong:</strong> {error}
          </div>
        )}

        {activeTab === 'profile' && (
          <section className="panel">
            <div className="section-heading">
              <div>
                <div className="eyebrow">STEP 01</div>
                <h2>{isEditing ? 'Update your profile' : 'Tell us about yourself'}</h2>
                <p>
                  Share your background, skills and preferences so we can
                  understand your career direction.
                </p>
              </div>
            </div>

            <form onSubmit={handleProfileSubmit}>
              <div className="form-grid">
                <div className="form-field">
                  <label htmlFor="fullName">Full name *</label>
                  <input
                    id="fullName"
                    name="fullName"
                    value={form.fullName}
                    onChange={handleChange}
                    placeholder="Enter your name"
                    required
                  />
                </div>

                <div className="form-field">
                  <label htmlFor="email">Email *</label>
                  <input
                    id="email"
                    name="email"
                    type="email"
                    value={form.email}
                    onChange={handleChange}
                    placeholder="you@example.com"
                    required
                  />
                </div>

                <div className="form-field">
                  <label htmlFor="education">Education *</label>
                  <input
                    id="education"
                    name="education"
                    value={form.education}
                    onChange={handleChange}
                    placeholder="e.g. B.E. Computer Science"
                    required
                  />
                </div>

                <div className="form-field">
                  <label htmlFor="branch">Branch / Specialization</label>
                  <input
                    id="branch"
                    name="branch"
                    value={form.branch}
                    onChange={handleChange}
                    placeholder="e.g. Computer Science"
                  />
                </div>

                <div className="form-field full-width">
                  <label htmlFor="technicalSkills">Technical skills *</label>
                  <textarea
                    id="technicalSkills"
                    name="technicalSkills"
                    value={form.technicalSkills}
                    onChange={handleChange}
                    placeholder="e.g. Python, Java, SQL, Machine Learning"
                    required
                    rows="3"
                  />
                  <small>Separate skills using commas.</small>
                </div>

                <div className="form-field full-width">
                  <label htmlFor="skillProficiency">Skill proficiency</label>
                  <textarea
                    id="skillProficiency"
                    name="skillProficiency"
                    value={form.skillProficiency}
                    onChange={handleChange}
                    placeholder="e.g. Python: Advanced, Java: Beginner, SQL: Intermediate"
                    rows="2"
                  />
                </div>

                <div className="form-field">
                  <label htmlFor="interests">Interests</label>
                  <textarea
                    id="interests"
                    name="interests"
                    value={form.interests}
                    onChange={handleChange}
                    placeholder="e.g. AI, programming, analytics"
                    rows="3"
                  />
                </div>

                <div className="form-field">
                  <label htmlFor="hobbies">Hobbies</label>
                  <textarea
                    id="hobbies"
                    name="hobbies"
                    value={form.hobbies}
                    onChange={handleChange}
                    placeholder="Tell us about your hobbies"
                    rows="3"
                  />
                </div>

                <div className="form-field">
                  <label htmlFor="projects">Projects</label>
                  <textarea
                    id="projects"
                    name="projects"
                    value={form.projects}
                    onChange={handleChange}
                    placeholder="Mention projects you have completed"
                    rows="3"
                  />
                </div>

                <div className="form-field">
                  <label htmlFor="experience">Experience</label>
                  <textarea
                    id="experience"
                    name="experience"
                    value={form.experience}
                    onChange={handleChange}
                    placeholder="Internships, work experience or activities"
                    rows="3"
                  />
                </div>

                <div className="form-field">
                  <label htmlFor="preferredWorkEnvironment">
                    Preferred work environment
                  </label>
                  <select
                    id="preferredWorkEnvironment"
                    name="preferredWorkEnvironment"
                    value={form.preferredWorkEnvironment}
                    onChange={handleChange}
                  >
                    <option value="">Select preference</option>
                    <option value="Collaborative">Collaborative</option>
                    <option value="Analytical">Analytical</option>
                    <option value="Creative">Creative</option>
                    <option value="Independent">Independent</option>
                  </select>
                </div>

                <div className="form-field">
                  <label htmlFor="learningPreference">Learning preference</label>
                  <select
                    id="learningPreference"
                    name="learningPreference"
                    value={form.learningPreference}
                    onChange={handleChange}
                  >
                    <option value="">Select preference</option>
                    <option value="Project Based Learning">
                      Project Based Learning
                    </option>
                    <option value="Self Learning">Self Learning</option>
                    <option value="Courses">Courses</option>
                    <option value="Classroom Learning">Classroom Learning</option>
                  </select>
                </div>

                <div className="form-field full-width">
                  <label htmlFor="careerGoal">Career goal</label>
                  <input
                    id="careerGoal"
                    name="careerGoal"
                    value={form.careerGoal}
                    onChange={handleChange}
                    placeholder="e.g. Machine Learning Engineer"
                  />
                </div>
              </div>

              <div className="form-actions">
                <p>* Required fields</p>
                <button className="primary-button" type="submit" disabled={loading}>
                 {loading
  ? 'Saving your profile...'
  : isEditing
    ? 'Save Changes'
    : 'Save profile & discover careers'}
                  {!loading && <span>→</span>}
                </button>
              </div>
            </form>
          </section>
        )}

        {activeTab === 'careers' && (
          <section className="results-section">
            <div className="section-heading">
              <div>
                <div className="eyebrow">STEP 02</div>
                <h2>Your career possibilities</h2>
                <p>
                  Explore the careers ranked using your current profile.
                  Select one to understand your skill gaps and roadmap.
                </p>
              </div>
              {profile && (
                <div className="profile-chip">
                  Profile #{profile.id}
                </div>
              )}
            </div>

            {recommendations.length === 0 ? (
              <div className="empty-state">
                No career recommendations were returned for this profile.
              </div>
            ) : (
              <div className="career-grid">
                {recommendations.map((career, index) => (
                  <article className="career-card" key={career.careerTitle}>
                    <div className="career-card-top">
                      <span className="rank-label">OPTION {index + 1}</span>
                      <span className="match-score">
                        {career.matchPercentage}% match
                      </span>
                    </div>

                    <h3>{career.careerTitle}</h3>

                    <div className="score-track">
                      <div
                        className="score-fill"
                        style={{
                          width: `${Math.max(0, Math.min(100, career.matchPercentage || 0))}%`,
                        }}
                      />
                    </div>

                    <div className="career-detail">
                      <strong>Matched skills</strong>
                      <div className="tag-list">
                        {(career.matchedSkills || []).length > 0
                          ? career.matchedSkills.map((skill) => (
                              <span className="skill-tag matched" key={skill}>
                                {skill}
                              </span>
                            ))
                          : <span className="muted-text">No matched skills listed</span>}
                      </div>
                    </div>

                    <div className="career-detail">
                      <strong>Skills to develop</strong>
                      <div className="tag-list">
                        {(career.missingSkills || []).slice(0, 5).map((skill) => (
                          <span className="skill-tag missing" key={skill}>
                            {skill}
                          </span>
                        ))}
                        {(!career.missingSkills || career.missingSkills.length === 0) && (
                          <span className="muted-text">No missing skills listed</span>
                        )}
                      </div>
                    </div>

                    <div className="career-detail">
                      <strong>Why this career?</strong>
                      <ul className="reason-list">
                        {(career.reasons || []).map((reason, reasonIndex) => (
                          <li key={reasonIndex}>{reason}</li>
                        ))}
                      </ul>
                    </div>

                    <button
                      className="primary-button card-button"
                      onClick={() => handleCareerSelect(career)}
                    >
                      View skill gaps & roadmap <span>→</span>
                    </button>
                  </article>
                ))}
              </div>
            )}
          </section>
        )}

        {activeTab === 'roadmap' && (
          <section className="results-section">
            <div className="section-heading">
              <div>
                <div className="eyebrow">STEP 03</div>
                <h2>Your learning roadmap</h2>
                <p>
                  A practical sequence of skills and activities to help you
                  work towards your selected career.
                </p>
              </div>
              {selectedCareer && (
                <div className="profile-chip">{selectedCareer.careerTitle}</div>
              )}
            </div>

            {detailsLoading ? (
              <div className="empty-state">Preparing your roadmap...</div>
            ) : (
              <>
                {skillGap && (
                  <div className="panel gap-panel">
                    <h3>Skill gap analysis</h3>
                    <p className="panel-description">
                      Skills already matched and skills you can work on next.
                    </p>

                    <div className="gap-columns">
                      <div>
                        <h4>Matched skills</h4>
                        <div className="tag-list">
                          {(skillGap.matchedSkills || []).map((skill) => (
                            <span className="skill-tag matched" key={skill}>
                              {skill}
                            </span>
                          ))}
                          {(!skillGap.matchedSkills ||
                            skillGap.matchedSkills.length === 0) && (
                            <span className="muted-text">No matched skills</span>
                          )}
                        </div>
                      </div>

                      <div>
                        <h4>Skills to improve</h4>
                        <div className="gap-list">
                          {(skillGap.missingSkills || []).map((item, index) => (
                            <div className="gap-item" key={`${item.skill}-${index}`}>
                              <div>
                                <strong>{item.skill}</strong>
                                <p>{item.reason}</p>
                              </div>
                              <span className={`priority ${String(item.priority || '').toLowerCase()}`}>
                                {item.priority}
                              </span>
                            </div>
                          ))}
                          {(!skillGap.missingSkills ||
                            skillGap.missingSkills.length === 0) && (
                            <span className="muted-text">
                              No missing skills found for this career.
                            </span>
                          )}
                        </div>
                      </div>
                    </div>
                  </div>
                )}

                {roadmap && (
                  <div className="panel roadmap-panel">
                    <div className="roadmap-heading">
                      <div>
                        <h3>Step-by-step learning plan</h3>
                        <p className="panel-description">
                          {roadmap.totalSteps} learning steps for {roadmap.careerTitle}.
                        </p>
                      </div>
                      <span className="step-count">
                        {roadmap.totalSteps} STEPS
                      </span>
                    </div>

                    {(roadmap.steps || []).length === 0 ? (
                      <div className="empty-state">
                        No additional learning steps were generated. You may
                        already match the listed skills for this career.
                      </div>
                    ) : (
                      <div className="timeline">
                        {roadmap.steps.map((step) => (
                          <article className="timeline-item" key={step.stepNumber}>
                            <div className="timeline-number">
                              {step.stepNumber}
                            </div>
                            <div className="timeline-content">
                              <div className="timeline-top">
                                <h4>{step.skill}</h4>
                                <span className={`priority ${String(step.priority || '').toLowerCase()}`}>
                                  {step.priority}
                                </span>
                              </div>
                              <p><strong>Learn:</strong> {step.learningActivity}</p>
                              <p><strong>Practice:</strong> {step.practicalTask}</p>
                              <span className="duration">
                                Estimated duration: {step.estimatedDuration}
                              </span>
                            </div>
                          </article>
                        ))}
                      </div>
                    )}
                  </div>
                )}

                <button
                  className="outline-button back-button"
                  onClick={() => setActiveTab('careers')}
                >
                  ← Back to career options
                </button>
              </>
            )}
          </section>
        )}

        <footer className="footer">
          <span>CareerDNA</span>
          <span>Discover yourself. Develop your future.</span>
        </footer>
      </main>
    </div>
  )
}

export default App
