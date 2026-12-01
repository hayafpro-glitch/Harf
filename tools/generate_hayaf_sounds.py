import numpy as np, wave, os, math
from pathlib import Path
SR=44100
ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'app/src/main/assets/sounds'
OUT.mkdir(parents=True,exist_ok=True)
STYLES={
 'iphone': dict(freq=1760,decay=.045,noise=.23,bright=.42,body=.20,tail=.0,shape='soft',dur=.082),
 'android':dict(freq=2380,decay=.034,noise=.40,bright=.78,body=.12,tail=.0,shape='crisp',dur=.074),
 'bubble':dict(freq=690,decay=.085,noise=.08,bright=.10,body=.65,tail=.55,shape='round',dur=.145),
 'soft':dict(freq=1120,decay=.060,noise=.12,bright=.20,body=.48,tail=.12,shape='soft',dur=.105),
 'classic':dict(freq=1480,decay=.050,noise=.29,bright=.52,body=.25,tail=.0,shape='crisp',dur=.090),
 'mechanical':dict(freq=920,decay=.060,noise=.56,bright=.62,body=.35,tail=.18,shape='clack',dur=.125),
 'glass':dict(freq=2240,decay=.105,noise=.04,bright=.18,body=.30,tail=.82,shape='bell',dur=.175),
 'typewriter':dict(freq=780,decay=.072,noise=.68,bright=.70,body=.25,tail=.10,shape='clack',dur=.145),
}
KINDS={
 'char':dict(gain=0.76,fmul=1.00,dur=1.00,noise=1.0),
 'space':dict(gain=0.82,fmul=.76,dur=1.28,noise=.82),
 'bksp':dict(gain=0.72,fmul=1.18,dur=.82,noise=1.15),
 'enter':dict(gain=0.86,fmul=.88,dur=1.48,noise=1.20),
}

def env_exp(t, attack, decay):
    return (1-np.exp(-t/max(attack,1e-5)))*np.exp(-t/max(decay,1e-5))

def lowpass_noise(rng,n,alpha):
    x=rng.normal(0,1,n); y=np.empty(n); y[0]=x[0]
    for i in range(1,n): y[i]=alpha*y[i-1]+(1-alpha)*x[i]
    return y

def make(style,kind):
    p=STYLES[style].copy(); k=KINDS[kind]
    dur=p['dur']*k['dur']; n=int(SR*dur); t=np.arange(n)/SR
    seed=sum(ord(c) for c in style+kind)+20261201; rng=np.random.default_rng(seed)
    f=p['freq']*k['fmul']
    attack=.00045 if p['shape'] in ('crisp','clack') else .0012
    decay=p['decay']*k['dur']
    e=env_exp(t,attack,decay)
    # Dense, short broadband contact transient, softened differently per design.
    raw=rng.normal(0,1,n)
    bright=lowpass_noise(rng,n,.12 if p['bright']>.5 else .55)
    noise=(raw*(p['bright'])+bright*(1-p['bright']))*e*p['noise']*k['noise']
    # A tactile resonant body, never a sustained electronic beep.
    phase=2*np.pi*f*t
    body=(np.sin(phase)+.28*np.sin(phase*2.03)+.10*np.sin(phase*3.1))*e*p['body']
    sig=noise*.23+body*.25
    # Signature-specific secondary transient / resonance.
    if style=='iphone':
        sig += .13*np.sin(2*np.pi*f*1.35*t)*env_exp(t,.001,.025)
        sig += .06*np.sin(2*np.pi*f*.72*t)*env_exp(np.maximum(0,t-.012),.001,.018)*(t>=.012)
    elif style=='android':
        sig += .18*lowpass_noise(rng,n,.18)*env_exp(t,.0002,.012)
        sig += .08*np.sin(2*np.pi*f*1.7*t)*env_exp(t,.0005,.018)
    elif style=='bubble':
        # Rounded pop: downward pitch sweep plus soft low-frequency body.
        sweep=f*(1-.32*np.minimum(t/dur,1))
        ph=2*np.pi*np.cumsum(sweep)/SR
        sig += .25*np.sin(ph)*env_exp(t,.002,.055)
        sig += .08*np.sin(2*np.pi*240*t)*env_exp(t,.004,.075)
    elif style=='soft':
        sig += .10*np.sin(2*np.pi*f*.66*t)*env_exp(t,.002,.045)
    elif style=='classic':
        sig += .14*lowpass_noise(rng,n,.24)*env_exp(t,.0003,.014)
    elif style=='mechanical':
        sig += .19*lowpass_noise(rng,n,.08)*env_exp(t,.0002,.009)
        sig += .11*np.sin(2*np.pi*f*.48*t)*env_exp(np.maximum(0,t-.006),.0004,.022)*(t>=.006)
    elif style=='glass':
        sig += .26*np.sin(2*np.pi*f*1.51*t)*env_exp(t,.001,.075)
        sig += .13*np.sin(2*np.pi*f*2.24*t)*env_exp(t,.001,.050)
    elif style=='typewriter':
        sig += .22*lowpass_noise(rng,n,.07)*env_exp(t,.0002,.010)
        sig += .10*np.sin(2*np.pi*f*.55*t)*env_exp(np.maximum(0,t-.009),.0003,.027)*(t>=.009)
    # Key-specific identity: space is fuller, delete is sharper, enter has a two-part confirm.
    if kind=='space':
        sig += .12*np.sin(2*np.pi*f*.58*t)*env_exp(t,.003,.055)
    elif kind=='bksp':
        sig += .14*lowpass_noise(rng,n,.10)*env_exp(t,.0002,.008)
    elif kind=='enter':
        sig += .10*np.sin(2*np.pi*f*.82*t)*env_exp(t,.002,.060)
        delay=int(.018*SR)
        if delay<n:
            tt=t[:n-delay]
            sig[delay:] += .10*np.sin(2*np.pi*f*.72*tt)*env_exp(tt,.0005,.022)
    # Smooth final fade, prevent clicks and normalize to conservative peak.
    fade=max(8,int(.004*SR)); sig[-fade:]*=np.linspace(1,0,fade)
    peak=np.max(np.abs(sig)) or 1
    target=.34*k['gain'] # approx -12 dBFS peak; leaves headroom for phone output gain
    sig=sig/peak*target
    pcm=np.int16(np.clip(sig,-1,1)*32767)
    with wave.open(str(OUT/f'{style}_{kind}.wav'),'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes(pcm.tobytes())

for s in STYLES:
  for k in KINDS: make(s,k)
print('generated',len(STYLES)*len(KINDS),'custom 44.1kHz PCM WAV samples')
