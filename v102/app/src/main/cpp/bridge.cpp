#include <jni.h>
#include "engine.hpp"
static Engine engine;
extern "C" JNIEXPORT jint JNICALL Java_com_msa_preview_NativeLab_preview(JNIEnv*,jclass){return engine.preview();}
extern "C" JNIEXPORT jint JNICALL Java_com_msa_preview_NativeLab_commit(JNIEnv*,jclass){return engine.commit();}
extern "C" JNIEXPORT void JNICALL Java_com_msa_preview_NativeLab_trace(JNIEnv*,jclass,jboolean on){engine.trace(on);}
extern "C" JNIEXPORT jlong JNICALL Java_com_msa_preview_NativeLab_traces(JNIEnv*,jclass){return engine.traces();}
extern "C" JNIEXPORT jintArray JNICALL Java_com_msa_preview_NativeLab_nextEight(JNIEnv* env,jclass){auto values=engine.nextEight();jint data[8];for(int i=0;i<8;i++)data[i]=values[i];auto result=env->NewIntArray(8);if(result)env->SetIntArrayRegion(result,0,8,data);return result;}
