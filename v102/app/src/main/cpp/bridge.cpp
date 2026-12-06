#include <jni.h>
#include "engine.hpp"
static Engine engine;
extern "C" JNIEXPORT jint JNICALL Java_com_msa_preview_NativeLab_preview(JNIEnv*,jclass){return engine.preview();}
extern "C" JNIEXPORT jint JNICALL Java_com_msa_preview_NativeLab_commit(JNIEnv*,jclass){return engine.commit();}
extern "C" JNIEXPORT void JNICALL Java_com_msa_preview_NativeLab_trace(JNIEnv*,jclass,jboolean on){engine.trace(on);}
extern "C" JNIEXPORT jlong JNICALL Java_com_msa_preview_NativeLab_traces(JNIEnv*,jclass){return engine.traces();}
