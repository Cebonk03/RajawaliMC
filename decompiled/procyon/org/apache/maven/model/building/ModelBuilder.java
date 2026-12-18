// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.building;

import org.apache.maven.model.Model;
import java.io.File;

public interface ModelBuilder
{
    ModelBuildingResult build(final ModelBuildingRequest p0) throws ModelBuildingException;
    
    ModelBuildingResult build(final ModelBuildingRequest p0, final ModelBuildingResult p1) throws ModelBuildingException;
    
    Result<? extends Model> buildRawModel(final File p0, final int p1, final boolean p2);
}
